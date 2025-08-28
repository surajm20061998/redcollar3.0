package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.storage.ImageStorageService;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderImages;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class StitchingCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private ImageStorageService imageStorageService;

    public void completeStitchingOrderTask(ProjectVerification verification) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "STITCHING");

            Long processInstanceId = verification.getProcessId();
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Stitching");

            Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
            if (!optionalOrder.isPresent()) {
                throw new RuntimeException("Order not found: " + verification.getOrderId());
            }
            Order order = optionalOrder.get();
            
            String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
            logger.info("Sending json payload to the portal: {}", jsonPayload);

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", verification.getOrderId());
            params.put("stitchType", verification.getStitchType());
            params.put("threadType", verification.getThreadType());
            params.put("orderStatus", "stitching completed");

            processUtility.completeTask(taskId, "StitchingOperatorOne", params);
            logger.info("Stitching completed on the manuf side!");
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }

    public void completeStitchingOrderTask(ProjectVerification verification, byte[] imageBytes, String ext) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "STITCHING");
            completeStitchingOrderTask(verification);

            if (imageBytes != null && imageBytes.length > 0) {
                String key = imageStorageService.upload(imageBytes, ext);
                Order order = orderRepository.findById(verification.getOrderId())
                        .orElseThrow(() -> new RuntimeException("Order not found"));
                if (order.getOrderImages() == null) {
                    order.setOrderImages(new OrderImages());
                }
                order.getOrderImages().setImageForStage("STITCHING", key);
                orderRepository.save(order);
                logger.info("Stitching image uploaded, key={} saved", key);
            }
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }
}
