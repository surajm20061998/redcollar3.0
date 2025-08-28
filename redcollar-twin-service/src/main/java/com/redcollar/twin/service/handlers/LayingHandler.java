package com.redcollar.twin.service.handlers;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.drools.core.process.instance.WorkItemHandler;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.model.Order;
import com.redcollar.twin.config.RabbitMQConfig;
import com.redcollar.twin.storage.ImageStorageService;
import com.redcollar.twin.dto.QcRequest;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import com.redcollar.repositories.OrderRepository;

import org.jbpm.services.api.ProcessService;

import java.util.Map;
import java.util.HashMap;

@Component("LayingTwin")
public class LayingHandler implements WorkItemHandler {
    private static final Logger logger = LoggerFactory.getLogger(LayingHandler.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired 
    private OrderRepository orderRepository;

    @Autowired
    private ImageStorageService imageStorageService;

    @Autowired
    private ProcessService processService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {
        Object raw = workItem.getParameter("id");
        Long orderId = (raw instanceof Number) ? ((Number) raw).longValue() : null;
        String fabricType = (String) workItem.getParameter("fabricType");
        String layingMethod = (String) workItem.getParameter("layingMethod");

        try {
            MDC.put("orderId", String.valueOf(orderId));
            MDC.put("twinProcessId", String.valueOf(workItem.getProcessInstanceId()));
            MDC.put("stage", "LAYING");
            if (fabricType != null) MDC.put("fabricType", fabricType);
            if (layingMethod != null) MDC.put("layingMethod", layingMethod);
            logger.info("Executing Laying Twin handler for orderId={}, fabricType={}, layingMethod={}", orderId, fabricType, layingMethod);

            if (orderId == null) {
                throw new IllegalArgumentException("Invalid or missing orderId");
            } else {
                try {
                    Order order = orderRepository.findById(orderId)
                        .orElseThrow(() -> new RuntimeException("Order not found"));
                    Long manufProcessId = order.getProcessId();
                    MDC.put("manufProcessId", String.valueOf(manufProcessId));

                    // Try process variables first, then fallback to DB-mapped key
                    long twinProcessInstanceId = workItem.getProcessInstanceId();
                    String imageKeyVar = null;
                    String imageStageVar = null;
                    try {
                        Object k = processService.getProcessInstanceVariable(twinProcessInstanceId, "imageKey");
                        if (k instanceof String) {
                            imageKeyVar = (String) k;
                        }
                    } catch (Exception ex) {
                        logger.warn("Could not read process var imageKey for twinProcessId={}", twinProcessInstanceId, ex);
                    }
                    try {
                        Object s = processService.getProcessInstanceVariable(twinProcessInstanceId, "imageStage");
                        if (s instanceof String) {
                            imageStageVar = (String) s;
                        }
                    } catch (Exception ex) {
                        logger.warn("Could not read process var imageStage for twinProcessId={}", twinProcessInstanceId, ex);
                    }
                    boolean downloaded = false;
                    String effectiveImageKey = null;
                    if (imageKeyVar != null && (imageStageVar == null || "LAYING".equalsIgnoreCase(imageStageVar))) {
                        effectiveImageKey = imageKeyVar;
                        downloaded = true;
                        logger.info("Using laying image from process var, imageKey={}", effectiveImageKey);
                    }
                    if (!downloaded && order.getOrderImages() != null) {
                        String key = order.getOrderImages().getImageForStage("LAYING");
                        if (key != null) {
                            effectiveImageKey = key;
                            logger.info("Using laying image from DB, imageKey={}", effectiveImageKey);
                        }
                    }

                    // Send QC request via RabbitMQ
                    if (effectiveImageKey != null) {
                        try {
                            QcRequest qcRequest = new QcRequest(
                                orderId, 
                                twinProcessInstanceId, 
                                manufProcessId, 
                                "LAYING", 
                                effectiveImageKey, 
                                "LAYING_QUALITY"
                            );
                            
                            // Add laying-specific parameters
                            qcRequest.setFabricType(fabricType);
                            qcRequest.setLayingMethod(layingMethod);
                            
                            rabbitTemplate.convertAndSend(
                                RabbitMQConfig.QC_EXCHANGE, 
                                RabbitMQConfig.LAYING_QC_QUEUE, 
                                qcRequest
                            );
                            logger.info("Published QC request to LAYING_QC queue: orderId={}, imageKey={}, fabricType={}, layingMethod={}", 
                                      orderId, effectiveImageKey, fabricType, layingMethod);
                            
                        } catch (Exception ex) {
                            logger.error("Failed to publish QC request for orderId={}, stage=LAYING", orderId, ex);
                        }
                    } else {
                        logger.warn("No image key available for QC request for orderId={}, stage=LAYING", orderId);
                    }

                    // Note: Sync message with QC data will be sent by QcResponseConsumer after QC completion
                    Map<String, Object> results = new HashMap<>();
                    results.put("status", "confirmed");
                    manager.completeWorkItem(workItem.getId(), results);
        
                } catch (Exception e) {
                    logger.error("Failed to execute Twin handler for orderId={}", orderId, e);
                    manager.abortWorkItem(workItem.getId());
                } finally {
                    MDC.clear();
                }
            }
        } catch (Exception e) {
            logger.error("Failed to execute Twin handler for orderId={}", orderId, e);
            manager.abortWorkItem(workItem.getId());
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        manager.abortWorkItem(workItem.getId());
        logger.warn("Laying task aborted for workItemId={}", workItem.getId());
    }
}
