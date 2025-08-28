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
import org.jbpm.services.api.ProcessService;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import com.redcollar.repositories.OrderRepository;

import java.util.Map;
import java.util.HashMap;

@Component("PackagingTwin")
public class PackagingHandler implements WorkItemHandler {
    private static final Logger logger = LoggerFactory.getLogger(PackagingHandler.class);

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
        try {
            MDC.put("orderId", String.valueOf(orderId));
            MDC.put("twinProcessId", String.valueOf(workItem.getProcessInstanceId()));
            MDC.put("stage", "PACKAGING");
            logger.info("Executing Packaging Twin handler for orderId={} twinProcessId={}", orderId, workItem.getProcessInstanceId());

            if (orderId == null) {
                throw new IllegalArgumentException("Invalid or missing orderId");
            } else {
                try {
                    Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
                    Long manufProcessId = (Long) order.getProcessId();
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
                    if (imageKeyVar != null && (imageStageVar == null || "PACKAGING".equalsIgnoreCase(imageStageVar))) {
                        effectiveImageKey = imageKeyVar;
                        downloaded = true;
                        logger.info("Using packaging image from process var, imageKey={}", effectiveImageKey);
                    }
                    if (!downloaded && order.getOrderImages() != null) {
                        String key = order.getOrderImages().getImageForStage("PACKAGING");
                        if (key != null) {
                            effectiveImageKey = key;
                            logger.info("Using packaging image from DB, imageKey={}", effectiveImageKey);
                        }
                    }

                    // Send QC request via RabbitMQ
                    if (effectiveImageKey != null) {
                        try {
                            QcRequest qcRequest = new QcRequest(
                                orderId, 
                                twinProcessInstanceId, 
                                manufProcessId, 
                                "PACKAGING", 
                                effectiveImageKey, 
                                "PACKAGING_QUALITY"
                            );
                            
                            rabbitTemplate.convertAndSend(
                                RabbitMQConfig.QC_EXCHANGE, 
                                RabbitMQConfig.PACKAGING_QC_QUEUE, 
                                qcRequest
                            );
                            logger.info("Published QC request to PACKAGING_QC queue: orderId={}, imageKey={}", orderId, effectiveImageKey);
                            
                        } catch (Exception ex) {
                            logger.error("Failed to publish QC request for orderId={}, stage=PACKAGING", orderId, ex);
                        }
                    } else {
                        logger.warn("No image key available for QC request for orderId={}, stage=PACKAGING", orderId);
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
    }
}
