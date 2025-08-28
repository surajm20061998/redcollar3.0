package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.apache.tools.ant.util.ProcessUtil;
import org.jbpm.services.api.ProcessService;
import org.jbpm.services.api.RuntimeDataService;
import org.jbpm.services.api.model.UserTaskInstanceDesc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.messaging.RabbitMQProducer;
import com.redcollar.manuf.storage.ImageStorageService;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderImages;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class StitchingNotifyTwinService {
    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    @Autowired
    private ProcessService processService;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private ImageStorageService imageStorageService;

    public void notifyTwin(ProjectVerification projectVerification, String task) throws Exception {
        notifyTwin(projectVerification, task, null);
    }

    public void notifyTwin(ProjectVerification projectVerification, String task, String imagePath) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (projectVerification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(projectVerification.getOrderId()));
            if (projectVerification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(projectVerification.getProcessId()));
            org.slf4j.MDC.put("stage", OrderStage.STITCHING.name());

            Optional<Order> optionalOrder = orderRepository.findById(projectVerification.getOrderId());
            if (!optionalOrder.isPresent()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }

            Order order = optionalOrder.get();
            // Update stage first and persist immediately
            order.setCurrentStage(OrderStage.STITCHING);
            orderRepository.save(order);

            // Optional image upload and persistence
            String imageKey = null;
            if (imagePath != null && !imagePath.trim().isEmpty()) {
                try {
                    byte[] data = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(imagePath));
                    String ext = "jpeg";
                    int dot = imagePath.lastIndexOf('.');
                    if (dot > -1 && dot < imagePath.length() - 1) {
                        ext = imagePath.substring(dot + 1).toLowerCase();
                    }
                    String key = imageStorageService.upload(data, "image." + ext);
                    imageKey = key;
                    OrderImages images = order.getOrderImages();
                    if (images == null) {
                        images = new OrderImages();
                        order.setOrderImages(images);
                    }
                    images.setImageForStage(OrderStage.STITCHING.name(), key);
                    orderRepository.save(order);
                    logger.info("Uploaded image for orderId={}, stage=STITCHING, key={}", order.getId(), key);
                } catch (Exception ex) {
                    logger.error("Image upload failed for orderId={} at STITCHING using path {}", order.getId(), imagePath, ex);
                }
            }

            Long processInstanceId = order.getProcessId();
            Boolean qualityChecked = (Boolean) processService.getProcessInstanceVariable(processInstanceId, "qualityChecked");
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Stitching");

            if (qualityChecked != null && qualityChecked) {
                processUtility.completeTask(taskId, "StitchingOperatorOne", null);
                logger.info("Quality already checked for orderId={}, skipping RabbitMQ send for '{}'", order.getId(), task);
                order.setOrderStatus(task + " Completed (Already Checked)");
                order.setOrderStatusMessage("orderID: " + order.getId() + ": " + task + " skipped twin sync (already checked)");
            } else {
                order.setOrderStatus(task + " Completed");
                order.setOrderStatusMessage("orderID: " + order.getId() + ": " + task + " completed");

                // Send to twin
                Map<String, Object> payload = new HashMap<>();
                payload.put("orderId", order.getId());
                payload.put("processId", projectVerification.getProcessId());
                payload.put("message", task + " done");
                if (imageKey != null) {
                    payload.put("imageKey", imageKey);
                    payload.put("stage", OrderStage.STITCHING.name());
                }

                String json = new ObjectMapper().writeValueAsString(payload);
                rabbitMQProducer.sendMessage(json);
                logger.info("Manuf {} sync request sent to Twin for orderId= {}.", task, order.getId());
            }

            orderRepository.save(order);
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }
}
