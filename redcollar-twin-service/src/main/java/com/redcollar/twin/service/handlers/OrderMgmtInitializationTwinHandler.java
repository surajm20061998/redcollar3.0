package com.redcollar.twin.service.handlers;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemManager;
import org.kie.api.runtime.process.WorkItemHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.model.Order;
import com.redcollar.repositories.OrderRepository;
import com.redcollar.twin.config.RabbitMQConfig;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;

@Component("OrderMgmtInitializationTwin")
public class OrderMgmtInitializationTwinHandler implements WorkItemHandler {

    private static final Logger logger = LoggerFactory.getLogger(OrderMgmtInitializationTwinHandler.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private OrderRepository orderRepository;

    @PostConstruct
    public void afterInit() {
        logger.info("Spring has injected rabbitTemplate: {}", rabbitTemplate);
    }

    @Override
    @Transactional
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {
        try {
            Object raw = workItem.getParameter("id");
            Long orderId = (raw instanceof Number) ? ((Number) raw).longValue() : null;
            MDC.put("orderId", String.valueOf(orderId));
            MDC.put("twinProcessId", String.valueOf(workItem.getProcessInstanceId()));
            MDC.put("stage", "ORDER_MGMT_INIT");
            logger.info("Executing OrderMgmtInitializationTwin handler for orderId={} twinProcessId={}", orderId, workItem.getProcessInstanceId());

            if (orderId == null) {
                throw new IllegalArgumentException("Invalid or missing orderId");
            }

            try {
                Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
                Long processId = (Long) order.getProcessId(); // The processId is for the manuf process
                MDC.put("manufProcessId", String.valueOf(processId));

                Map<String, Object> payload = new HashMap<>();
                payload.put("orderId", orderId);
                payload.put("message", "order verification synced by twin");
                payload.put("processId", processId);
                
                ObjectMapper mapper = new ObjectMapper();
                String jsonMessage = mapper.writeValueAsString(payload);
                rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, jsonMessage);
                logger.info("Sending order-mgmt initialization sync message: {}", jsonMessage);

                Map<String, Object> results = new HashMap<>();
                results.put("status", "confirmed");
                manager.completeWorkItem(workItem.getId(), results);
    
            } catch (Exception e) {
                logger.error("Failed to execute Twin handler for orderId={}", orderId, e);
                manager.abortWorkItem(workItem.getId());
            }
        } finally {
            MDC.clear();
        }
    }


    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        logger.warn("Aborting custom Twin work item for orderId={}", workItem.getParameter("orderId"));
        manager.abortWorkItem(workItem.getId());
    }
}
