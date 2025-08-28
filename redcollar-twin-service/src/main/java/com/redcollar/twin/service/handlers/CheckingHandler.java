package com.redcollar.twin.service.handlers;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.drools.core.process.instance.WorkItemHandler;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.model.Order;
import com.redcollar.repositories.OrderRepository;
import com.redcollar.twin.config.RabbitMQConfig;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.jbpm.services.api.ProcessService;

import java.util.HashMap;
import java.util.Map;

@Component("CheckingTwin")
public class CheckingHandler implements WorkItemHandler {

    private static final Logger logger = LoggerFactory.getLogger(CheckingHandler.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired 
    private OrderRepository orderRepository;

    @Autowired
    private ProcessService processService;

    @Value("${qc.aggregate.threshold:70}")
    private int aggregateThreshold;

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {
        try {
            Object raw = workItem.getParameter("id");
            Long orderId = (raw instanceof Number) ? ((Number) raw).longValue() : null;
            MDC.put("orderId", String.valueOf(orderId));
            MDC.put("twinProcessId", String.valueOf(workItem.getProcessInstanceId()));
            MDC.put("stage", "CHECKING");
            logger.info("Executing Checking Twin handler for orderId={} twinProcessId={}", orderId, workItem.getProcessInstanceId());

            if (orderId == null) {
                throw new IllegalArgumentException("Invalid or missing orderId");
            }

            try {
                Order order = orderRepository.findById(orderId)
                        .orElseThrow(() -> new RuntimeException("Order not found"));
                Long manufProcessId = order.getProcessId();
                MDC.put("manufProcessId", String.valueOf(manufProcessId));

                Map<String, Object> payload = new HashMap<>();
                payload.put("orderId", orderId);
                payload.put("processId", manufProcessId);

                long twinProcessInstanceId = workItem.getProcessInstanceId();

                int sum = 0;
                int count = 0;
                Integer s1 = readIntVar(twinProcessInstanceId, "samplingQcScore");
                if (s1 != null) { sum += s1; count++; }
                Integer s2 = readIntVar(twinProcessInstanceId, "layingQcScore");
                if (s2 != null) { sum += s2; count++; }
                Integer s3 = readIntVar(twinProcessInstanceId, "markingQcScore");
                if (s3 != null) { sum += s3; count++; }
                Integer s4 = readIntVar(twinProcessInstanceId, "cuttingQcScore");
                if (s4 != null) { sum += s4; count++; }
                Integer s5 = readIntVar(twinProcessInstanceId, "stitchingQcScore");
                if (s5 != null) { sum += s5; count++; }

                int aggregate = (count > 0) ? (sum / count) : 0;
                String finalStatus = (aggregate >= aggregateThreshold) ? "PASS" : "FAIL";

                // persist aggregate vars for traceability
                try {
                    processService.setProcessVariable(twinProcessInstanceId, "aggregateQcScore", aggregate);
                    processService.setProcessVariable(twinProcessInstanceId, "finalQcStatus", finalStatus);
                } catch (Exception ex) {
                    logger.warn("Could not set aggregate QC process vars for twinProcessId={}", twinProcessInstanceId, ex);
                }

                payload.put("aggregateQcScore", aggregate);
                payload.put("finalQcStatus", finalStatus);
                payload.put("message", "PASS".equals(finalStatus) ? "checking succeeded" : "checking failed");

                String jsonMessage = new ObjectMapper().writeValueAsString(payload);
                rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, jsonMessage); 
                logger.info("Sending checking message: {}", jsonMessage);

                Map<String, Object> results = new HashMap<>();
                results.put("status", "confirmed");
                manager.completeWorkItem(workItem.getId(), results);

            } catch (Exception e) {
                logger.error("Failed to execute CheckingTwin handler for orderId={}", orderId, e);
                manager.abortWorkItem(workItem.getId());
            }
        } finally {
            MDC.clear();
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        manager.abortWorkItem(workItem.getId());
    }

    private Integer readIntVar(long processInstanceId, String varName) {
        try {
            Object v = processService.getProcessInstanceVariable(processInstanceId, varName);
            if (v instanceof Number) return ((Number) v).intValue();
            if (v != null) {
                try { return Integer.valueOf(v.toString()); } catch (Exception ignore) { return null; }
            }
        } catch (Exception ex) {
            logger.warn("Failed to read process var '{}' for twinProcessId={}", varName, processInstanceId, ex);
        }
        return null;
    }
}
