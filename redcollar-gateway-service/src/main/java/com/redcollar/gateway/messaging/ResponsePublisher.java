package com.redcollar.gateway.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.gateway.config.RabbitMQConfig;
import com.redcollar.gateway.plugin.context.PluginResult;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ResponsePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public ResponsePublisher(RabbitTemplate rabbitTemplate,
                             ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(PluginResult result) {
        try {
            String payload = objectMapper.writeValueAsString(result);
            System.out.println("Publishing to exchange: " + RabbitMQConfig.TASK_RESPONSE_EXCHANGE + 
                             ", routingKey: " + result.getOrderId() + 
                             ", payload: " + payload.substring(0, Math.min(100, payload.length())) + "...");
            
            // send to our response exchange; routingKey can be anything (we used "#")
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.TASK_RESPONSE_EXCHANGE,
                    result.getOrderId(),  // fits our "#"
                    payload
            );
        } catch (Exception e) {
            System.err.println("Error publishing result: " + e.getMessage());
            e.printStackTrace();
        }
    }
}