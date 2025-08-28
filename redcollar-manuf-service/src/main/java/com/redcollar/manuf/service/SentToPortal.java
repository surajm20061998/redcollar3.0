package com.redcollar.manuf.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

public class SentToPortal {
    private static final Logger logger = LoggerFactory.getLogger(SentToPortal.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String buildJson(Order order, String message) {
        try {
            Map<String, Object> portalPayload = new HashMap<>();
            portalPayload.put("orderId", order.getId());
            portalPayload.put("message", message);
            // Sent to portal after portal is being setup
            return objectMapper.writeValueAsString(portalPayload);
        } catch (Exception e) {
            logger.error("Failed to generate portal JSON for orderId={}", order.getId(), e);
            return "{}";
        }
    }
}
