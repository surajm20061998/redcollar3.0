package com.redcollar.twin.service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.twin.config.RabbitMQConfig;
import com.redcollar.twin.dto.QcResponse;
import org.jbpm.services.api.ProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.redcollar.repositories.OrderRepository;
import com.redcollar.model.Order;

import java.util.HashMap;
import java.util.Map;

/**
 * Consumer for QC responses from Gateway service
 * Updates Twin process variables with quality check results
 * Triggers sync with manufacturing service after QC completion
 */
@Service
public class QcResponseConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(QcResponseConsumer.class);
    
    @Autowired
    private ProcessService processService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private OrderRepository orderRepository;

    @RabbitListener(queues = RabbitMQConfig.MARKING_QC_RESPONSE_QUEUE)
    public void handleMarkingQcResponse(String message) {
        handleQcResponse(message, "MARKING");
    }

    @RabbitListener(queues = RabbitMQConfig.LAYING_QC_RESPONSE_QUEUE)
    public void handleLayingQcResponse(String message) {
        handleQcResponse(message, "LAYING");
    }

    @RabbitListener(queues = RabbitMQConfig.CUTTING_QC_RESPONSE_QUEUE)
    public void handleCuttingQcResponse(String message) {
        handleQcResponse(message, "CUTTING");
    }

    @RabbitListener(queues = RabbitMQConfig.STITCHING_QC_RESPONSE_QUEUE)
    public void handleStitchingQcResponse(String message) {
        handleQcResponse(message, "STITCHING");
    }

    @RabbitListener(queues = RabbitMQConfig.PRESSING_QC_RESPONSE_QUEUE)
    public void handlePressingQcResponse(String message) {
        handleQcResponse(message, "PRESSING");
    }

    @RabbitListener(queues = RabbitMQConfig.PACKAGING_QC_RESPONSE_QUEUE)
    public void handlePackagingQcResponse(String message) {
        handleQcResponse(message, "PACKAGING");
    }

    @RabbitListener(queues = RabbitMQConfig.SHIPPING_QC_RESPONSE_QUEUE)
    public void handleShippingQcResponse(String message) {
        handleQcResponse(message, "SHIPPING");
    }

    @RabbitListener(queues = RabbitMQConfig.SAMPLING_QC_RESPONSE_QUEUE)
    public void handleSamplingQcResponse(String message) {
        handleQcResponse(message, "SAMPLING");
    }

    private void handleQcResponse(String message, String expectedStage) {
        try {
            QcResponse qcResponse = objectMapper.readValue(message, QcResponse.class);
            
            MDC.put("orderId", String.valueOf(qcResponse.getOrderId()));
            MDC.put("twinProcessId", String.valueOf(qcResponse.getTwinProcessId()));
            MDC.put("stage", qcResponse.getStage());
            
            logger.info("Received QC response for orderId={}, stage={}, status={}, score={}, confidence={}", 
                       qcResponse.getOrderId(), qcResponse.getStage(), qcResponse.getQcStatus(), 
                       qcResponse.getQcScore(), qcResponse.getQcConfidence());
            
            // Validate stage matches expected
            if (!expectedStage.equalsIgnoreCase(qcResponse.getStage())) {
                logger.warn("Stage mismatch: expected={}, received={} for orderId={}", 
                          expectedStage, qcResponse.getStage(), qcResponse.getOrderId());
                return;
            }
            
            // Update process variables with QC results
            Long twinProcessId = qcResponse.getTwinProcessId();
            if (twinProcessId != null && twinProcessId > 0) {
                updateProcessVariables(twinProcessId, qcResponse);
                
                // Send sync message to manufacturing service with QC data
                sendSyncMessageToManufacturing(qcResponse);
            } else {
                logger.warn("Invalid twin process ID for QC response: orderId={}, twinProcessId={}", 
                          qcResponse.getOrderId(), twinProcessId);
            }
            
        } catch (Exception e) {
            logger.error("Failed to process QC response for stage={}, message={}", expectedStage, message, e);
        } finally {
            MDC.clear();
        }
    }
    
    private void updateProcessVariables(Long twinProcessId, QcResponse qcResponse) {
        try {
            String stage = qcResponse.getStage().toLowerCase();
            
            // Set QC results for this stage
            if (qcResponse.getQcScore() != null) {
                processService.setProcessVariable(twinProcessId, stage + "QcScore", qcResponse.getQcScore());
            }
            if (qcResponse.getQcStatus() != null) {
                processService.setProcessVariable(twinProcessId, stage + "QcStatus", qcResponse.getQcStatus());
            }
            if (qcResponse.getQcConfidence() != null) {
                processService.setProcessVariable(twinProcessId, stage + "QcConfidence", qcResponse.getQcConfidence());
            }
            if (qcResponse.getQcRemarks() != null) {
                processService.setProcessVariable(twinProcessId, stage + "QcRemarks", qcResponse.getQcRemarks());
            }
            
            logger.info("Updated process variables for twinProcessId={}, stage={}, score={}, status={}", 
                       twinProcessId, qcResponse.getStage(), qcResponse.getQcScore(), qcResponse.getQcStatus());
                       
        } catch (Exception ex) {
            logger.error("Failed to set process variables for twinProcessId={}, stage={}", 
                        twinProcessId, qcResponse.getStage(), ex);
        }
    }
    
    private void sendSyncMessageToManufacturing(QcResponse qcResponse) {
        try {
            // Get manufacturing process ID from order
            Order order = orderRepository.findById(qcResponse.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
            Long manufProcessId = (Long) order.getProcessId();
            
            // Create sync payload with QC data
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", qcResponse.getOrderId());
            payload.put("stage", qcResponse.getStage());
            payload.put("message", qcResponse.getStage().toLowerCase() + " synced by twin");
            payload.put("processId", manufProcessId);
            
            // Include QC data
            if (qcResponse.getQcScore() != null) {
                payload.put("qcScore", qcResponse.getQcScore());
            }
            if (qcResponse.getQcStatus() != null) {
                payload.put("qcStatus", qcResponse.getQcStatus());
            }
            if (qcResponse.getQcConfidence() != null) {
                payload.put("qcConfidence", qcResponse.getQcConfidence());
            }
            if (qcResponse.getQcRemarks() != null) {
                payload.put("qcRemarks", qcResponse.getQcRemarks());
            }
            
            String jsonMessage = objectMapper.writeValueAsString(payload);
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, jsonMessage);
            
            logger.info("Sent sync message to manufacturing with QC data: orderId={}, stage={}, score={}, status={}", 
                       qcResponse.getOrderId(), qcResponse.getStage(), qcResponse.getQcScore(), qcResponse.getQcStatus());
                       
        } catch (Exception ex) {
            logger.error("Failed to send sync message to manufacturing for orderId={}, stage={}", 
                        qcResponse.getOrderId(), qcResponse.getStage(), ex);
        }
    }
}
