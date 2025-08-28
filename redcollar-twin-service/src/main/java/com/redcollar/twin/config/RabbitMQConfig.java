package com.redcollar.twin.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Existing Twin to Manuf communication
    public static final String QUEUE_NAME = "manuf_mq";
    public static final String EXCHANGE_NAME = "twin.ex";
    public static final String ROUTING_KEY = "twin.to.manuf";

    // QC Exchange for Quality Check requests and responses
    public static final String QC_EXCHANGE = "redcollar.qc.exchange";
    
    // QC Request Queues (Twin -> Gateway)
    public static final String MARKING_QC_QUEUE = "MARKING_QC";
    public static final String LAYING_QC_QUEUE = "LAYING_QC";
    public static final String CUTTING_QC_QUEUE = "CUTTING_QC";
    public static final String STITCHING_QC_QUEUE = "STITCHING_QC";
    public static final String PRESSING_QC_QUEUE = "PRESSING_QC";
    public static final String PACKAGING_QC_QUEUE = "PACKAGING_QC";
    public static final String SHIPPING_QC_QUEUE = "SHIPPING_QC";
    public static final String SAMPLING_QC_QUEUE = "SAMPLING_QC";
    
    // QC Response Queues (Gateway -> Twin)
    public static final String MARKING_QC_RESPONSE_QUEUE = "MARKING_QC_RESPONSE";
    public static final String LAYING_QC_RESPONSE_QUEUE = "LAYING_QC_RESPONSE";
    public static final String CUTTING_QC_RESPONSE_QUEUE = "CUTTING_QC_RESPONSE";
    public static final String STITCHING_QC_RESPONSE_QUEUE = "STITCHING_QC_RESPONSE";
    public static final String PRESSING_QC_RESPONSE_QUEUE = "PRESSING_QC_RESPONSE";
    public static final String PACKAGING_QC_RESPONSE_QUEUE = "PACKAGING_QC_RESPONSE";
    public static final String SHIPPING_QC_RESPONSE_QUEUE = "SHIPPING_QC_RESPONSE";
    public static final String SAMPLING_QC_RESPONSE_QUEUE = "SAMPLING_QC_RESPONSE";

    // Existing Twin Queue and Exchange
    @Bean
    public Queue twinQueue() {
        return new Queue(QUEUE_NAME, true); // durable
    }

    @Bean
    public TopicExchange twinExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding twinBinding(Queue twinQueue, TopicExchange twinExchange) {
        return BindingBuilder.bind(twinQueue).to(twinExchange).with(ROUTING_KEY);
    }

    // QC Exchange
    @Bean
    public TopicExchange qcExchange() {
        return new TopicExchange(QC_EXCHANGE);
    }

    // QC Request Queues (for Gateway to consume)
    @Bean
    public Queue markingQcQueue() {
        return QueueBuilder.durable(MARKING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue layingQcQueue() {
        return QueueBuilder.durable(LAYING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue cuttingQcQueue() {
        return QueueBuilder.durable(CUTTING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue stitchingQcQueue() {
        return QueueBuilder.durable(STITCHING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue pressingQcQueue() {
        return QueueBuilder.durable(PRESSING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue packagingQcQueue() {
        return QueueBuilder.durable(PACKAGING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue shippingQcQueue() {
        return QueueBuilder.durable(SHIPPING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue samplingQcQueue() {
        return QueueBuilder.durable(SAMPLING_QC_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    // QC Response Queues (for Twin to consume responses)
    @Bean
    public Queue markingQcResponseQueue() {
        return QueueBuilder.durable(MARKING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue layingQcResponseQueue() {
        return QueueBuilder.durable(LAYING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue cuttingQcResponseQueue() {
        return QueueBuilder.durable(CUTTING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue stitchingQcResponseQueue() {
        return QueueBuilder.durable(STITCHING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue pressingQcResponseQueue() {
        return QueueBuilder.durable(PRESSING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue packagingQcResponseQueue() {
        return QueueBuilder.durable(PACKAGING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue shippingQcResponseQueue() {
        return QueueBuilder.durable(SHIPPING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Queue samplingQcResponseQueue() {
        return QueueBuilder.durable(SAMPLING_QC_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    // Bind QC Request Queues to QC Exchange
    @Bean
    public Binding markingQcBinding(Queue markingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(markingQcQueue).to(qcExchange).with(MARKING_QC_QUEUE);
    }

    @Bean
    public Binding layingQcBinding(Queue layingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(layingQcQueue).to(qcExchange).with(LAYING_QC_QUEUE);
    }

    @Bean
    public Binding cuttingQcBinding(Queue cuttingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(cuttingQcQueue).to(qcExchange).with(CUTTING_QC_QUEUE);
    }

    @Bean
    public Binding stitchingQcBinding(Queue stitchingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(stitchingQcQueue).to(qcExchange).with(STITCHING_QC_QUEUE);
    }

    @Bean
    public Binding pressingQcBinding(Queue pressingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(pressingQcQueue).to(qcExchange).with(PRESSING_QC_QUEUE);
    }

    @Bean
    public Binding packagingQcBinding(Queue packagingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(packagingQcQueue).to(qcExchange).with(PACKAGING_QC_QUEUE);
    }

    @Bean
    public Binding shippingQcBinding(Queue shippingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(shippingQcQueue).to(qcExchange).with(SHIPPING_QC_QUEUE);
    }

    @Bean
    public Binding samplingQcBinding(Queue samplingQcQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(samplingQcQueue).to(qcExchange).with(SAMPLING_QC_QUEUE);
    }

    // Bind QC Response Queues to QC Exchange
    @Bean
    public Binding markingQcResponseBinding(Queue markingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(markingQcResponseQueue).to(qcExchange).with(MARKING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding layingQcResponseBinding(Queue layingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(layingQcResponseQueue).to(qcExchange).with(LAYING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding cuttingQcResponseBinding(Queue cuttingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(cuttingQcResponseQueue).to(qcExchange).with(CUTTING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding stitchingQcResponseBinding(Queue stitchingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(stitchingQcResponseQueue).to(qcExchange).with(STITCHING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding pressingQcResponseBinding(Queue pressingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(pressingQcResponseQueue).to(qcExchange).with(PRESSING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding packagingQcResponseBinding(Queue packagingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(packagingQcResponseQueue).to(qcExchange).with(PACKAGING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding shippingQcResponseBinding(Queue shippingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(shippingQcResponseQueue).to(qcExchange).with(SHIPPING_QC_RESPONSE_QUEUE);
    }

    @Bean
    public Binding samplingQcResponseBinding(Queue samplingQcResponseQueue, TopicExchange qcExchange) {
        return BindingBuilder.bind(samplingQcResponseQueue).to(qcExchange).with(SAMPLING_QC_RESPONSE_QUEUE);
    }

    // JSON converter for incoming messages
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
