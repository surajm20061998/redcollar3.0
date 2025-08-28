package com.redcollar.gateway.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.gateway.config.RabbitMQConfig;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class ResponseConsumer {

    private final ObjectMapper objectMapper;

    public ResponseConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(
            queues = RabbitMQConfig.TASK_RESPONSE_QUEUE,
            containerFactory = "manualAckContainerFactory"
    )
    public void receive(
            String message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag
    ) {
        try {
            PluginResult result = objectMapper.readValue(message, PluginResult.class);
            
            // Log the received result
            System.out.println("Received response: " + result.getOrderId() + " - " + result.getPluginName() + " - " + result.getStatus());
            
            // Acknowledge the message
            channel.basicAck(tag, false);

        } catch (Exception e) {
            e.printStackTrace();
            // Reject the message if processing fails
            try {
                channel.basicReject(tag, false);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
} 