package com.redcollar.manuf.messaging;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.config.RabbitMQConfig;
import com.redcollar.manuf.service.CheckingCompletionService;
import com.redcollar.manuf.service.CuttingCompletionService;
import com.redcollar.manuf.service.LayingCompletionService;
import com.redcollar.manuf.service.MarkingCompletionService;
import com.redcollar.manuf.service.OrderQcUpdateService;
import com.redcollar.manuf.service.PackagingCompletionService;
import com.redcollar.manuf.service.PressingCompletionService;
import com.redcollar.manuf.service.SamplingCompletionService;
import com.redcollar.manuf.service.ShippingCompletionService;
import com.redcollar.manuf.service.StitchingCompletionService;
import com.redcollar.manuf.service.VerifyOrderCompletionService;
import com.redcollar.model.ProjectVerification;

@Component
public class RabbitMQConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);

    @Autowired
    private VerifyOrderCompletionService verifyOrderCompletionService;
    @Autowired
    private SamplingCompletionService samplingCompletionService;
    @Autowired
    private LayingCompletionService layingCompletionService;
    @Autowired
    private MarkingCompletionService markingCompletionService;
    @Autowired
    private CuttingCompletionService cuttingCompletionService;
    @Autowired
    private StitchingCompletionService stitchingCompletionService;
    @Autowired
    private CheckingCompletionService checkingCompletionService;
    @Autowired
    private PressingCompletionService pressingCompletionService;
    @Autowired
    private PackagingCompletionService packagingCompletionService;
    @Autowired
    private ShippingCompletionService shippingCompletionService;
    @Autowired
    private OrderQcUpdateService orderQcUpdateService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = "manuf_mq", ackMode = "MANUAL")
    public void listen(String jsonMessage, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws Exception {
        logger.info("Received message from Twin: {}", jsonMessage);

        Long orderId = null;
        Long processId = null;
        String message = null;
        String stage = null;
        Integer qcScore = null;
        String qcStatus = null;
        Double qcConfidence = null;
        String qcRemarks = null;
        Integer aggregateQcScore = null;
        String finalQcStatus = null;

        try {
            Map<String, Object> msg = objectMapper.readValue(jsonMessage, new TypeReference<Map<String, Object>>() {});
            orderId = Long.valueOf(msg.get("orderId").toString());
            processId = Long.valueOf(msg.get("processId").toString());
            message = msg.get("message").toString();
            // Optional QC fields
            Object st = msg.get("stage");
            stage = (st != null ? st.toString() : null);
            Object scoreObj = msg.get("qcScore");
            if (scoreObj instanceof Number) {
                qcScore = ((Number) scoreObj).intValue();
            } else if (scoreObj != null) {
                try { qcScore = Integer.valueOf(scoreObj.toString()); } catch (Exception ignore) {}
            }
            Object statusObj = msg.get("qcStatus");
            qcStatus = (statusObj != null ? statusObj.toString() : null);
            Object confObj = msg.get("qcConfidence");
            if (confObj instanceof Number) {
                qcConfidence = ((Number) confObj).doubleValue();
            } else if (confObj != null) {
                try { qcConfidence = Double.valueOf(confObj.toString()); } catch (Exception ignore) {}
            }
            Object remarksObj = msg.get("qcRemarks");
            qcRemarks = (remarksObj != null ? remarksObj.toString() : null);
            Object aggObj = msg.get("aggregateQcScore");
            if (aggObj instanceof Number) {
                aggregateQcScore = ((Number) aggObj).intValue();
            } else if (aggObj != null) {
                try { aggregateQcScore = Integer.valueOf(aggObj.toString()); } catch (Exception ignore) {}
            }
            Object finalObj = msg.get("finalQcStatus");
            finalQcStatus = (finalObj != null ? finalObj.toString() : null);
            // Set MDC context after parsing
            org.slf4j.MDC.put("orderId", String.valueOf(orderId));
            org.slf4j.MDC.put("manufProcessId", String.valueOf(processId));
            if (stage != null) { org.slf4j.MDC.put("stage", stage); }
            logger.info("Parsed message: '{}' , orderId: {}, processId: {}", message, orderId, processId);
        } catch (Exception e) {
            logger.error("JSON parsing or extraction failed for: {}", jsonMessage, e);
            channel.basicReject(tag, false);
            return;
        }

        ProjectVerification verification = new ProjectVerification();
        verification.setOrderId(orderId);
        verification.setProcessId(processId);

        try {
            switch (message) {
                case "order verification synced by twin":
                    verifyOrderCompletionService.completeVerifyOrderTask(verification, true);
                    logger.info("Successfully completed the manuf orderMgmtInit task.");
                    channel.basicAck(tag, false);
                    break;

                case "sampling synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    samplingCompletionService.completeSamplingOrderTask(verification);
                    logger.info("Received message from Twin to sync sampling.");
                    channel.basicAck(tag, false);
                    break;

                case "laying synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    layingCompletionService.completeLayingOrderTask(verification);
                    logger.info("Received message from Twin to sync laying.");
                    channel.basicAck(tag, false);
                    break;

                case "marking synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    markingCompletionService.completeMarkingOrderTask(verification);
                    logger.info("Received message from Twin to sync marking.");
                    channel.basicAck(tag, false);
                    break;

                case "cutting synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    cuttingCompletionService.completeCuttingOrderTask(verification);
                    logger.info("Received message from Twin to sync cutting.");
                    channel.basicAck(tag, false);
                    break;

                case "stitching synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    stitchingCompletionService.completeStitchingOrderTask(verification);
                    logger.info("Received message from Twin to sync stitching.");
                    channel.basicAck(tag, false);
                    break;

                case "checking synced by twin":
                    // Fallback: treat as pass when no aggregate payload present (legacy)
                    // If aggregate fields were included, persist them
                    if (finalQcStatus != null || aggregateQcScore != null) {
                        orderQcUpdateService.applyAggregate(orderId, aggregateQcScore, finalQcStatus);
                    }
                    checkingCompletionService.completeCheckingOrderTask(verification, true);
                    logger.info("Received message from Twin to sync checking.");
                    channel.basicAck(tag, false);
                    break;

                case "checking failed":
                    // Persist aggregate QC if provided and determine pass/fail from final status when present
                    if (finalQcStatus != null || aggregateQcScore != null) {
                        orderQcUpdateService.applyAggregate(orderId, aggregateQcScore, finalQcStatus);
                    }
                    boolean passFail = (finalQcStatus != null) ? "PASS".equalsIgnoreCase(finalQcStatus) : false;
                    checkingCompletionService.completeCheckingOrderTask(verification, passFail);
                    logger.info("Checking failed from the twin, go back to stitching.");
                    channel.basicAck(tag, false);
                    break;

                case "checking succeeded":
                    if (finalQcStatus != null || aggregateQcScore != null) {
                        orderQcUpdateService.applyAggregate(orderId, aggregateQcScore, finalQcStatus);
                    }
                    boolean passed = (finalQcStatus != null) ? "PASS".equalsIgnoreCase(finalQcStatus) : true;
                    checkingCompletionService.completeCheckingOrderTask(verification, passed);
                    logger.info("Quality check successfully passed!");
                    channel.basicAck(tag, false);
                    break;
                
                case "pressing synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    pressingCompletionService.completePressingOrderTask(verification);
                    logger.info("Received message from Twin to sync pressing.");
                    channel.basicAck(tag, false);
                    break;   

                case "packaging synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    packagingCompletionService.completePackagingOrderTask(verification);
                    logger.info("Received message from Twin to sync packaging.");
                    channel.basicAck(tag, false);
                    break;  
                
                case "shipping synced by twin":
                    if (stage != null) orderQcUpdateService.applyQcUpdate(orderId, stage, qcScore, qcStatus, qcConfidence, qcRemarks);
                    shippingCompletionService.completeShippingOrderTask(verification);
                    logger.info("Received message from Twin to sync shipping.");
                    channel.basicAck(tag, false);
                    break;  

                default:
                    logger.warn("Unhandled message type: {}", message);
                    channel.basicReject(tag, false);
                    break;
            }
        } catch (Exception e) {
            logger.error("Failed to complete task for message: '{}' , orderId: {}, processId: {}", message, orderId, processId, e);
            channel.basicReject(tag, false);
        } finally {
            org.slf4j.MDC.clear();
        }
    }

}
