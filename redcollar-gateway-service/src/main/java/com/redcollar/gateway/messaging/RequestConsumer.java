package com.redcollar.gateway.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.gateway.config.RabbitMQConfig;
import com.redcollar.gateway.model.TaskRequest;
import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.service.IntegrationService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class RequestConsumer {

    private final ObjectMapper objectMapper;
    private final IntegrationService integrationService;
    private final ConcurrentHashMap<String, Long> processedMessages = new ConcurrentHashMap<>();

    public RequestConsumer(ObjectMapper objectMapper,
                           IntegrationService integrationService) {
        this.objectMapper = objectMapper;
        this.integrationService = integrationService;
    }

    @RabbitListener(
            queues = RabbitMQConfig.TASK_REQUEST_QUEUE,
            containerFactory = "manualAckContainerFactory"
    )

    public void receive(
            String message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag
    ) {
        try {
            TaskRequest req = objectMapper.readValue(message, TaskRequest.class);
            
            // Create a unique key for this message
            String messageKey = req.getOrderId() + "-" + req.getTaskType() + "-" + req.getTimestamp();
            
            // Check if we've already processed this message recently (within 5 seconds)
            Long lastProcessed = processedMessages.get(messageKey);
            if (lastProcessed != null && System.currentTimeMillis() - lastProcessed < 5000) {
                System.out.println("Skipping duplicate message: " + messageKey);
                channel.basicAck(tag, false);
                return;
            }
            
            // Mark this message as processed
            processedMessages.put(messageKey, System.currentTimeMillis());
            
            // Clean up old entries (older than 1 minute)
            processedMessages.entrySet().removeIf(entry -> 
                System.currentTimeMillis() - entry.getValue() > 60000);
            
            System.out.println("Processing new message: " + messageKey);
            
            TaskContext ctx = new TaskContext(
                    req.getOrderId(),
                    req.getTaskType(),
                    req.getImageUrl(),
                    req.getTimestamp()
            );
            integrationService.processTask(ctx);

            // **ACK** only after success
            channel.basicAck(tag, false);

        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
            e.printStackTrace();
            // reject so it doesn't keep bouncing
            try {
                channel.basicReject(tag, false);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}