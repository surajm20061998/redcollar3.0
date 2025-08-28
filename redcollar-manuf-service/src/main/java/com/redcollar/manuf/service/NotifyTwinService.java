package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.jbpm.services.api.RuntimeDataService;
import org.jbpm.services.api.model.UserTaskInstanceDesc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.messaging.RabbitMQProducer;
import com.redcollar.manuf.storage.ImageStorageService;
import com.redcollar.model.Order;
import com.redcollar.model.OrderImages;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class NotifyTwinService {
    private static final Logger logger = LoggerFactory.getLogger(NotifyTwinService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    @Autowired
    private ImageStorageService imageStorageService;

    public void notifyTwin(ProjectVerification projectVerification, String task) throws Exception {
        notifyTwin(projectVerification, task, null);
    }

    public void notifyTwin(ProjectVerification projectVerification, String task, String imagePath) throws Exception {
        OrderStage stage = mapTaskToStage(task);
        try {
            if (projectVerification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(projectVerification.getOrderId()));
            if (projectVerification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(projectVerification.getProcessId()));
            if (stage != null) org.slf4j.MDC.put("stage", stage.name());

            logger.info("Start notifyTwin task={} orderId={}, processId={}", task, projectVerification.getOrderId(), projectVerification.getProcessId());
            Optional<Order> optionalOrder = orderRepository.findById(projectVerification.getOrderId());
            if (!optionalOrder.isPresent()) {
                logger.warn("Order not found for orderId={} in notifyTwin", projectVerification.getOrderId());
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }

            Order order = optionalOrder.get();
            // Update stage first and persist immediately
            if (stage != null) {
                order.setCurrentStage(stage);
                orderRepository.save(order);
            }

            // Optional image upload and persistence
            String imageKey = null;
            if (imagePath != null && !imagePath.trim().isEmpty() && stage != null) {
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
                    images.setImageForStage(stage.name(), key);
                    orderRepository.save(order);
                    logger.info("Uploaded image for orderId={}, stage={}, key={}", order.getId(), stage.name(), key);
                } catch (Exception ex) {
                    logger.error("Image upload failed for orderId={} at stage {} using path {}", order.getId(), task, imagePath, ex);
                }
            }

            order.setOrderStatus(task + " Completed");
            order.setOrderStatusMessage("orderID: " + order.getId() + ": " + task + " completed");

            // Send to twin
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", order.getId());
            payload.put("processId", projectVerification.getProcessId());
            payload.put("message", task + " done");
            if (imageKey != null) {
                payload.put("imageKey", imageKey);
                if (stage != null) {
                    payload.put("stage", stage.name());
                }
            }

            String json = new ObjectMapper().writeValueAsString(payload);
            rabbitMQProducer.sendMessage(json);
            logger.info("Sync request sent to Twin for task={} orderId={} processId={} stage={} imageKeyPresent={}", task, order.getId(), projectVerification.getProcessId(), (stage != null ? stage.name() : null), (imageKey != null));
            orderRepository.save(order);
        } finally {
            org.slf4j.MDC.clear();
        }
    }

    private OrderStage mapTaskToStage(String task) {
        if (task == null) return null;
        switch (task.toLowerCase()) {
            case "sampling": return OrderStage.SAMPLING;
            case "laying": return OrderStage.LAYING;
            case "marking": return OrderStage.MARKING;
            case "cutting": return OrderStage.CUTTING;
            case "stitching": return OrderStage.STITCHING;
            case "checking": return OrderStage.CHECKING;
            case "pressing": return OrderStage.PRESSING;
            case "packaging": return OrderStage.PACKAGING;
            case "shipping": return OrderStage.SHIPPING;
            default: return null;
        }
    }
}
