package com.redcollar.gateway.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.gateway.config.RabbitMQConfig;
import com.redcollar.gateway.dto.QcRequest;
import com.redcollar.gateway.dto.QcResponse;
import com.redcollar.gateway.plugin.PluginManager;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.plugin.context.TaskContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Consumer service for processing QC requests from Twin service
 * Invokes ML quality plugins and sends responses back
 */
@Service
public class QcConsumerService {
    
    private static final Logger logger = LoggerFactory.getLogger(QcConsumerService.class);
    
    @Autowired
    private PluginManager pluginManager;
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.MARKING_QC_QUEUE)
    public void processMarkingQc(String message) {
        processQcRequest(message, "MARKING", RabbitMQConfig.MARKING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.LAYING_QC_QUEUE)
    public void processLayingQc(String message) {
        processQcRequest(message, "LAYING", RabbitMQConfig.LAYING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.CUTTING_QC_QUEUE)
    public void processCuttingQc(String message) {
        processQcRequest(message, "CUTTING", RabbitMQConfig.CUTTING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.STITCHING_QC_QUEUE)
    public void processStitchingQc(String message) {
        processQcRequest(message, "STITCHING", RabbitMQConfig.STITCHING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.PRESSING_QC_QUEUE)
    public void processPressingQc(String message) {
        processQcRequest(message, "PRESSING", RabbitMQConfig.PRESSING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.PACKAGING_QC_QUEUE)
    public void processPackagingQc(String message) {
        processQcRequest(message, "PACKAGING", RabbitMQConfig.PACKAGING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.SHIPPING_QC_QUEUE)
    public void processShippingQc(String message) {
        processQcRequest(message, "SHIPPING", RabbitMQConfig.SHIPPING_QC_RESPONSE_QUEUE);
    }

    @RabbitListener(queues = RabbitMQConfig.SAMPLING_QC_QUEUE)
    public void processSamplingQc(String message) {
        processQcRequest(message, "SAMPLING", RabbitMQConfig.SAMPLING_QC_RESPONSE_QUEUE);
    }

    private void processQcRequest(String message, String expectedStage, String responseQueue) {
        try {
            QcRequest qcRequest = objectMapper.readValue(message, QcRequest.class);
            
            MDC.put("orderId", String.valueOf(qcRequest.getOrderId()));
            MDC.put("twinProcessId", String.valueOf(qcRequest.getTwinProcessId()));
            MDC.put("stage", qcRequest.getStage());
            
            logger.info("Processing QC request for orderId={}, stage={}, qualityType={}, imageKey={}", 
                       qcRequest.getOrderId(), qcRequest.getStage(), qcRequest.getQualityType(), qcRequest.getImageKey());
            
            // Validate stage matches expected
            if (!expectedStage.equalsIgnoreCase(qcRequest.getStage())) {
                logger.warn("Stage mismatch: expected={}, received={} for orderId={}", 
                          expectedStage, qcRequest.getStage(), qcRequest.getOrderId());
                sendErrorResponse(qcRequest, responseQueue, "Stage mismatch error");
                return;
            }
            
            // Convert imageKey to MinIO URL format
            String imageUrl = convertImageKeyToUrl(qcRequest.getImageKey());
            
            // Create TaskContext for plugin
            TaskContext taskContext = new TaskContext(
                String.valueOf(qcRequest.getOrderId()),
                qcRequest.getQualityType(),
                imageUrl,
                Instant.now()
            );
            
            // Process with plugin manager
            PluginResult pluginResult = pluginManager.processTask(taskContext);
            
            if (pluginResult != null) {
                // Convert plugin result to QC response
                QcResponse qcResponse = convertToQcResponse(qcRequest, pluginResult);
                sendQcResponse(qcResponse, responseQueue);
            } else {
                logger.warn("No plugin result for QC request: orderId={}, stage={}", 
                          qcRequest.getOrderId(), qcRequest.getStage());
                sendErrorResponse(qcRequest, responseQueue, "No plugin available for quality type");
            }
            
        } catch (Exception e) {
            logger.error("Failed to process QC request for stage={}, message={}", expectedStage, message, e);
            try {
                QcRequest qcRequest = objectMapper.readValue(message, QcRequest.class);
                sendErrorResponse(qcRequest, responseQueue, "Processing error: " + e.getMessage());
            } catch (Exception parseEx) {
                logger.error("Failed to parse QC request for error response", parseEx);
            }
        } finally {
            MDC.clear();
        }
    }
    
    private String convertImageKeyToUrl(String imageKey) {
        if (imageKey == null) {
            return null;
        }
        
        // If already a URL, return as is
        if (imageKey.startsWith("http://") || imageKey.startsWith("https://")) {
            return imageKey;
        }
        
        // Convert MinIO key to URL format
        if (imageKey.startsWith("minio://")) {
            return imageKey;
        } else {
            return "minio://" + imageKey;
        }
    }
    
    private QcResponse convertToQcResponse(QcRequest qcRequest, PluginResult pluginResult) {
        QcResponse qcResponse = new QcResponse();
        qcResponse.setOrderId(qcRequest.getOrderId());
        qcResponse.setTwinProcessId(qcRequest.getTwinProcessId());
        qcResponse.setStage(qcRequest.getStage());
        qcResponse.setQcStatus(pluginResult.getStatus());
        qcResponse.setQcConfidence(pluginResult.getConfidence());
        qcResponse.setQcRemarks(pluginResult.getRemarks());
        qcResponse.setPluginName(pluginResult.getPluginName());
        qcResponse.setProcessedAt(pluginResult.getProcessedAt().toString());
        
        // Extract score from remarks if it's JSON
        if (pluginResult.getRemarks() != null) {
            try {
                JsonNode remarksJson = objectMapper.readTree(pluginResult.getRemarks());
                if (remarksJson.has("stage_score")) {
                    double score = remarksJson.get("stage_score").asDouble();
                    qcResponse.setQcScore((int) Math.round(score));
                }
            } catch (JsonProcessingException e) {
                // Remarks is not JSON, ignore
                logger.debug("Remarks is not JSON for orderId={}, stage={}", qcRequest.getOrderId(), qcRequest.getStage());
            }
        }
        
        return qcResponse;
    }
    
    private void sendQcResponse(QcResponse qcResponse, String responseQueue) {
        try {
            String responseMessage = objectMapper.writeValueAsString(qcResponse);
            rabbitTemplate.convertAndSend(RabbitMQConfig.QC_EXCHANGE, responseQueue, responseMessage);
            logger.info("Sent QC response to {}: orderId={}, stage={}, status={}, score={}", 
                       responseQueue, qcResponse.getOrderId(), qcResponse.getStage(), 
                       qcResponse.getQcStatus(), qcResponse.getQcScore());
        } catch (Exception e) {
            logger.error("Failed to send QC response to {}: orderId={}, stage={}", 
                        responseQueue, qcResponse.getOrderId(), qcResponse.getStage(), e);
        }
    }
    
    private void sendErrorResponse(QcRequest qcRequest, String responseQueue, String errorMessage) {
        try {
            QcResponse errorResponse = new QcResponse();
            errorResponse.setOrderId(qcRequest.getOrderId());
            errorResponse.setTwinProcessId(qcRequest.getTwinProcessId());
            errorResponse.setStage(qcRequest.getStage());
            errorResponse.setQcStatus("FAIL");
            errorResponse.setQcScore(0);
            errorResponse.setQcConfidence(0.5);
            errorResponse.setQcRemarks("Error: " + errorMessage);
            errorResponse.setPluginName("ErrorHandler");
            errorResponse.setProcessedAt(Instant.now().toString());
            
            sendQcResponse(errorResponse, responseQueue);
        } catch (Exception e) {
            logger.error("Failed to send error response: orderId={}, stage={}", 
                        qcRequest.getOrderId(), qcRequest.getStage(), e);
        }
    }
}
