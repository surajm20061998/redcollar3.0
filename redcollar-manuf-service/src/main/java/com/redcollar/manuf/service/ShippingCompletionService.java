package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class ShippingCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    public void completeShippingOrderTask(ProjectVerification verification) throws Exception {
        Map<String, String> prevMdc = MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            MDC.put("stage", OrderStage.SHIPPING.name());

            Long processInstanceId = verification.getProcessId();
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Shipping");

            Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
            if (!optionalOrder.isPresent()) {
                throw new RuntimeException("Order not found: " + verification.getOrderId());
            }
            Order order = optionalOrder.get();
            
            String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
            logger.info("Sending json payload to the portal: {}", jsonPayload);

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", verification.getOrderId());
            params.put("orderStatus", "shipping completed");

            processUtility.completeTask(taskId, "ShipperOne", params);
            logger.info("Shipping completed on the manuf side!");
        } finally {
            if (prevMdc != null) { MDC.setContextMap(prevMdc); } else { MDC.clear(); }
        }
    }
}
