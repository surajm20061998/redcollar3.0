package com.redcollar.gateway.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

    // Existing task queues
    public static final String TASK_REQUEST_QUEUE     = "redcollar.tasks";
    public static final String TASK_RESPONSE_EXCHANGE = "redcollar.tasks.response";
    public static final String TASK_RESPONSE_QUEUE    = "redcollar.tasks.responses";

    // QC Exchange and Queues for Quality Check workflow
    public static final String QC_EXCHANGE = "redcollar.qc.exchange";
    
    // QC Request Queues (Gateway consumes these from Twin)
    public static final String MARKING_QC_QUEUE = "MARKING_QC";
    public static final String LAYING_QC_QUEUE = "LAYING_QC";
    public static final String CUTTING_QC_QUEUE = "CUTTING_QC";
    public static final String STITCHING_QC_QUEUE = "STITCHING_QC";
    public static final String PRESSING_QC_QUEUE = "PRESSING_QC";
    public static final String PACKAGING_QC_QUEUE = "PACKAGING_QC";
    public static final String SHIPPING_QC_QUEUE = "SHIPPING_QC";
    public static final String SAMPLING_QC_QUEUE = "SAMPLING_QC";
    
    // QC Response Queues (Gateway publishes responses to Twin)
    public static final String MARKING_QC_RESPONSE_QUEUE = "MARKING_QC_RESPONSE";
    public static final String LAYING_QC_RESPONSE_QUEUE = "LAYING_QC_RESPONSE";
    public static final String CUTTING_QC_RESPONSE_QUEUE = "CUTTING_QC_RESPONSE";
    public static final String STITCHING_QC_RESPONSE_QUEUE = "STITCHING_QC_RESPONSE";
    public static final String PRESSING_QC_RESPONSE_QUEUE = "PRESSING_QC_RESPONSE";
    public static final String PACKAGING_QC_RESPONSE_QUEUE = "PACKAGING_QC_RESPONSE";
    public static final String SHIPPING_QC_RESPONSE_QUEUE = "SHIPPING_QC_RESPONSE";
    public static final String SAMPLING_QC_RESPONSE_QUEUE = "SAMPLING_QC_RESPONSE";

    // 1) Admin so Spring will auto‐declare all of our beans on the broker
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory cf) {
        RabbitAdmin admin = new RabbitAdmin(cf);
        admin.setAutoStartup(true);
        return admin;
    }

    // 2) The inbound "request" queue (existing)
    @Bean
    public Queue taskRequestQueue() {
        return new Queue(TASK_REQUEST_QUEUE, true);
    }

    // 3) The outbound "response" queue (existing)
    @Bean
    public Queue taskResponseQueue() {
        return QueueBuilder.durable(TASK_RESPONSE_QUEUE)
                .withArgument("x-max-length", 1000)  // Limit queue size
                .withArgument("x-overflow", "drop-head")  // Drop oldest when limit reached
                .build();
    }

    // 4) A topic exchange for responses (existing)
    @Bean
    public TopicExchange taskResponseExchange() {
        return new TopicExchange(TASK_RESPONSE_EXCHANGE);
    }

    // 5) Bind ONLY the response queue to that exchange (existing)
    @Bean
    public Binding bindingResponse(
            Queue taskResponseQueue,
            TopicExchange taskResponseExchange
    ) {
        return BindingBuilder
                .bind(taskResponseQueue)
                .to(taskResponseExchange)
                .with("#");
    }

    // QC Exchange for Quality Check workflow
    @Bean
    public TopicExchange qcExchange() {
        return new TopicExchange(QC_EXCHANGE);
    }

    // QC Request Queues (Gateway consumes from Twin)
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

    // QC Response Queues (Gateway publishes to Twin)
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

    // 6) Listener factory for AUTO‐ack mode
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory cf
    ) {
        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(cf);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        return factory;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory manualAckContainerFactory(
            ConnectionFactory cf
    ) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(cf);
        f.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        return f;
    }

}