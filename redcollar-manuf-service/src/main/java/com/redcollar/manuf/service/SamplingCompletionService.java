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
import com.redcollar.model.ProjectVerification;
import com.redcollar.model.OrderImages;
import com.redcollar.repositories.OrderRepository;

@Service
public class SamplingCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private ImageStorageService imageStorageService;

    public void completeSamplingOrderTask(ProjectVerification verification) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "SAMPLING");
            Long processInstanceId = verification.getProcessId();
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Sampling");

            Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
            if (!optionalOrder.isPresent()) {
                throw new RuntimeException("Order not found: " + verification.getOrderId());
            }
            Order order = optionalOrder.get();
            
            String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
            logger.info("Sending json payload to the portal: {}", jsonPayload);

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", verification.getOrderId());
            params.put("fabricType", verification.getFabricType());
            params.put("sampleSize", verification.getSampleSize());
            params.put("orderStatus", "sampling completed");

            processUtility.completeTask(taskId, "PatternMakerOne", params);
            logger.info("Sampling completed on the manuf side!");
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }

    /**
     * Overloaded method that also handles image upload to object storage.
     * @param verification project data
     * @param imageBytes   raw image bytes (e.g., from MultipartFile#getBytes())
     * @param extension    file extension without dot, e.g. "jpg" or "png"
     */
    public void completeSamplingOrderTask(ProjectVerification verification, byte[] imageBytes, String extension) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "SAMPLING");
            completeSamplingOrderTask(verification); // existing logic

            if (imageBytes != null && imageBytes.length > 0) {
                try {
                    String key = imageStorageService.upload(imageBytes, extension);
                    Order order = orderRepository.findById(verification.getOrderId())
                            .orElseThrow(() -> new RuntimeException("Order not found"));

                    if (order.getOrderImages() == null) {
                        order.setOrderImages(new OrderImages());
                    }
                    order.getOrderImages().setImageForStage("SAMPLING", key);
                    orderRepository.save(order);
                    logger.info("Sampling image uploaded, key={} saved to DB", key);
                } catch (Exception e) {
                    logger.error("Failed to upload sampling image", e);
                    throw e;
                }
            }
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }

}
