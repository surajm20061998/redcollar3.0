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
public class CuttingCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(CuttingCompletionService.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private ImageStorageService imageStorageService;

    public void completeCuttingOrderTask(ProjectVerification verification) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "CUTTING");
            logger.info("Start completeCuttingOrderTask orderId={}, processInstanceId={}", verification.getOrderId(), verification.getProcessId());
            Long processInstanceId = verification.getProcessId();
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Cutting");

            Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
            if (!optionalOrder.isPresent()) {
                logger.warn("Order not found for orderId={} in completeCuttingOrderTask", verification.getOrderId());
                throw new RuntimeException("Order not found: " + verification.getOrderId());
            }
            
            Order order = optionalOrder.get();
            
            String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
            logger.debug("Prepared portal payload for orderId={}, bytes={}", order.getId(), (jsonPayload != null ? jsonPayload.length() : 0));

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", verification.getOrderId());
            params.put("cuttingMethod", verification.getCuttingMethod());
            params.put("pieceCount", verification.getPieceCount());
            params.put("orderStatus", "cutting completed");

            processUtility.completeTask(taskId, "CutterOne", params);
            logger.info("Cutting completed on the manuf side!");
            logger.info("Completed completeCuttingOrderTask orderId={}, processInstanceId={}", verification.getOrderId(), processInstanceId);
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }

    public void completeCuttingOrderTask(ProjectVerification verification, byte[] imageBytes, String ext) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            org.slf4j.MDC.put("stage", "CUTTING");
            completeCuttingOrderTask(verification);

            if (imageBytes != null && imageBytes.length > 0) {
                String key = imageStorageService.upload(imageBytes, ext);
                Order order = orderRepository.findById(verification.getOrderId())
                        .orElseThrow(() -> new RuntimeException("Order not found"));
                if (order.getOrderImages() == null) {
                    order.setOrderImages(new OrderImages());
                }
                order.getOrderImages().setImageForStage("CUTTING", key);
                orderRepository.save(order);
                logger.info("Cutting image uploaded, key={} saved", key);
            }
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }
}
