package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
public class OrderValidationService {
    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    @Autowired
    private VerifyOrderCompletionService verifyOrderCompletionService;

    public void validateAndNotifyTwin(ProjectVerification projectVerification) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            if (projectVerification.getOrderId() != null) org.slf4j.MDC.put("orderId", String.valueOf(projectVerification.getOrderId()));
            if (projectVerification.getProcessId() != null) org.slf4j.MDC.put("manufProcessId", String.valueOf(projectVerification.getProcessId()));
            org.slf4j.MDC.put("stage", OrderStage.VERIFY_ORDER_DETAILS.name());
            Optional<Order> optionalOrder = orderRepository.findById(projectVerification.getOrderId());
            if (!optionalOrder.isPresent()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }

            Order order = optionalOrder.get();
            // Update stage first and persist immediately
            order.setCurrentStage(OrderStage.VERIFY_ORDER_DETAILS);
            orderRepository.save(order);

            boolean valid =
                order.getOrderNumber() != null &&
                order.getQuantity() > 0 &&
                (order.getSizeInternational() != null || order.getSizeUS() != null || order.getSizeEuro() != null) &&
                order.getSizeChest() != null &&
                order.getSizeCoatLength() != null &&
                order.getSizeSleeve() != null &&
                order.getSizeShoulders() != null &&
                order.getSizeWaist() != null &&
                order.getSizeHips() != null &&
                order.getSizeInseamLength() != null &&
                order.getSizeOutseamLength() != null;

            if (valid) {
                order.setOrderStatus("order verified");
                order.setOrderStatusMessage("Order verified");

                // Send to twin
                Map<String, Object> payload = new HashMap<>();
                payload.put("orderId", order.getId());
                payload.put("message", "order verified");
                payload.put("processId", projectVerification.getProcessId());

                String json = new ObjectMapper().writeValueAsString(payload);
                rabbitMQProducer.sendMessage(json);
            } else {
                order.setOrderStatus("order failed projectVerification");
                order.setOrderStatusMessage("Order projectVerification failed, sent back for editing");
                // If failed, don't send message to twin, 
                // and directly mark the the orderMgmgt task as completed with detailsverified set to false
                verifyOrderCompletionService.completeVerifyOrderTask(projectVerification, false);
                logger.info("Order projectVerification failed in manuf, task sent back to editing");
            }

            orderRepository.save(order);
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }
}
