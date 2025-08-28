package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class CheckingNotifyTwinService {
    private static final Logger logger = LoggerFactory.getLogger(CheckingNotifyTwinService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    public void notifyTwin(ProjectVerification projectVerification, String task) throws Exception {
        try {
            if (projectVerification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(projectVerification.getOrderId()));
            if (projectVerification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(projectVerification.getProcessId()));
            org.slf4j.MDC.put("stage", OrderStage.CHECKING.name());

            logger.info("Start notifyTwin (checking) task={} orderId={}, processId={}", task, projectVerification.getOrderId(), projectVerification.getProcessId());
            Optional<Order> optionalOrder = orderRepository.findById(projectVerification.getOrderId());
            if (!optionalOrder.isPresent()) {
                logger.warn("Order not found for orderId={} in notifyTwin (checking)", projectVerification.getOrderId());
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }

            Order order = optionalOrder.get();
            // Update stage first and persist immediately
            order.setCurrentStage(OrderStage.CHECKING);
            orderRepository.save(order);
            order.setOrderStatus("Checking is in progress");
            order.setOrderStatusMessage("orderID: " + order.getId() + ": " + task + " in progress");

            // Send to twin
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", order.getId());
            payload.put("processId", projectVerification.getProcessId());
            // Deterministic: always request twin to perform checking
            payload.put("message", task + " need to be done by twin");

            String json = new ObjectMapper().writeValueAsString(payload);
            rabbitMQProducer.sendMessage(json);
            logger.info("Sync request sent to Twin for task={} orderId={} processId={}", task, order.getId(), projectVerification.getProcessId());
            orderRepository.save(order);
        } finally {
            org.slf4j.MDC.clear();
        }
    }
}
