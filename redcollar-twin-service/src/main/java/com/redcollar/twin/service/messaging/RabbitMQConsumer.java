package com.redcollar.twin.service.messaging;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.redcollar.model.ProcessMapping;
import com.redcollar.repositories.ProcessMappingRepository;
import com.redcollar.twin.service.SignalTriggerService;

import org.jbpm.services.api.ProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RabbitMQConsumer {
    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConsumer.class);

    @Autowired
    private ProcessService processService;

    @Autowired
    private ProcessMappingRepository processMappingRepository;
    
    @Autowired
    private SignalTriggerService signalTriggerService;

    private String deploymendId = "redcollar-twin-kjar-1.0.0-SNAPSHOT";

    private String processId = "RedCollar.Twin";

    @RabbitListener(queues = "twin_mq", ackMode = "MANUAL")
    public void listen(String jsonMessage, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws Exception {
        try {
            logger.info("Received message from manuf: {}", jsonMessage);
        
            Map<String, Object> msg = new ObjectMapper().readValue(
            jsonMessage,new TypeReference<Map<String, Object>>() {});
        
            Long orderId = Long.valueOf(msg.get("orderId").toString());
            Long manufProcessId = Long.valueOf(msg.get("processId").toString());
            String message = msg.get("message").toString();
            String imageKey = msg.get("imageKey") != null ? msg.get("imageKey").toString() : null;
            String stage = msg.get("stage") != null ? msg.get("stage").toString() : null;
            MDC.put("orderId", String.valueOf(orderId));
            MDC.put("manufProcessId", String.valueOf(manufProcessId));
            MDC.put("message", message);
            if (stage != null) MDC.put("stage", stage);
            if (imageKey != null) {
                logger.info("Message contains imageKey for orderId={}, stage={}: {}", orderId, stage, imageKey);
            }

            if (message.equals("order verified")) {
                Map<String, Object> params = new HashMap<>();
                params.put("id", orderId);

                try {
                    Long twinProcessId = processService.startProcess(deploymendId, processId, params);
                    MDC.put("twinProcessId", String.valueOf(twinProcessId));
                    logger.info("Twin process started: ID {}", twinProcessId);

                    ProcessMapping mapping = new ProcessMapping();
                    mapping.setManufProcessId(manufProcessId);
                    mapping.setTwinProcessId(twinProcessId);
                    processMappingRepository.save(mapping);
                    // If image fields were provided (unlikely for verify), set them anyway
                    if (imageKey != null) {
                        processService.setProcessVariable(twinProcessId, "imageKey", imageKey);
                    }
                    if (stage != null) {
                        processService.setProcessVariable(twinProcessId, "imageStage", stage);
                    }
                    channel.basicAck(tag, false);
                } catch (Exception e) {
                    logger.error("Message failed, rejecting", e);
                    channel.basicReject(tag, false);
                }
            
            } else {
                ProcessMapping mapping = processMappingRepository.findByManufProcessId(manufProcessId)
                .orElseThrow(() -> new RuntimeException("No mapping found for manufProcessId: " + manufProcessId));

                Long twinProcessId = mapping.getTwinProcessId();
                MDC.put("twinProcessId", String.valueOf(twinProcessId));
                // Persist image references as process variables if present
                if (imageKey != null) {
                    processService.setProcessVariable(twinProcessId, "imageKey", imageKey);
                }
                if (stage != null) {
                    processService.setProcessVariable(twinProcessId, "imageStage", stage);
                }
                boolean selectedForChecking = "checking need to be done by twin".equals(message);
                processService.setProcessVariable(twinProcessId, "selectedForChecking", selectedForChecking);
                logger.info("Set process variable selectedForChecking={} for Twin Process ID={}", selectedForChecking, twinProcessId);
                
                signalTriggerService.triggerSignalForTask(message, manufProcessId);
                channel.basicAck(tag, false);
            }
        } finally {
            MDC.clear();
        }
    }
}
