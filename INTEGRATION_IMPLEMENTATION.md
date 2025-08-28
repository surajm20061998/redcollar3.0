# Gateway Service Integration Implementation

## Current State Analysis

After analyzing the codebase, I found that:

1. **Manufacturing Service** sends messages to **Twin Service** via `twin_mq` queue
2. **Twin Service** processes quality control and sends responses back to **Manufacturing Service** via `manuf_mq` queue
3. **Gateway Service** is standalone and processes `TaskRequest` messages from `redcollar.tasks` queue
4. **No Integration**: The gateway service is not connected to either manufacturing or twin services

## Integration Strategy: Twin Service → Gateway Service

The best integration point is in the **Twin Service** because:
- It already handles quality control logic
- It has access to order information
- It can trigger ML analysis when quality checks are needed

## Implementation Steps

### Step 1: Add Gateway Service Dependencies to Twin Service

Add the following to `redcollar-twin-service/pom.xml`:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```

### Step 2: Create TaskRequest Model in Twin Service

Create `redcollar-twin-service/src/main/java/com/redcollar/twin/model/TaskRequest.java`:

```java
package com.redcollar.twin.model;

import lombok.Data;
import java.time.Instant;

@Data
public class TaskRequest {
    private String orderId;
    private String taskType;
    private String imageUrl;
    private Instant timestamp;
}
```

### Step 3: Add Gateway Queue Configuration

Add to `redcollar-twin-service/src/main/java/com/redcollar/twin/config/RabbitMQConfig.java`:

```java
// Add these constants
public static final String GATEWAY_TASK_QUEUE = "redcollar.tasks";

// Add this bean
@Bean
public Queue gatewayTaskQueue() {
    return new Queue(GATEWAY_TASK_QUEUE, true);
}
```

### Step 4: Modify CheckingHandler to Send to Gateway

Update `redcollar-twin-service/src/main/java/com/redcollar/twin/service/handlers/CheckingHandler.java`:

```java
package com.redcollar.twin.service.handlers;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.drools.core.process.instance.WorkItemHandler;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.model.Order;
import com.redcollar.repositories.OrderRepository;
import com.redcollar.twin.RedCollarTwinApplication;
import com.redcollar.twin.config.RabbitMQConfig;
import com.redcollar.twin.model.TaskRequest;

import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.time.Instant;

@Component("CheckingTwin")
public class CheckingHandler implements WorkItemHandler {

    private static final Logger logger = LoggerFactory.getLogger(RedCollarTwinApplication.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired 
    private OrderRepository orderRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {
        Object raw = workItem.getParameter("id");
        Long orderId = (raw instanceof Number) ? ((Number) raw).longValue() : null;
        logger.info("Executing Checking Twin handler for orderId={}", orderId);

        if (orderId == null) {
            throw new IllegalArgumentException("Invalid or missing orderId");
        }

        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            Long manufProcessId = order.getProcessId();

            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", orderId);
            payload.put("processId", manufProcessId);

            Boolean selectedForChecking = (Boolean) workItem.getParameter("selectedForChecking");

            if (Boolean.TRUE.equals(selectedForChecking)) {
                // Send to gateway for ML analysis
                TaskRequest taskRequest = new TaskRequest();
                taskRequest.setOrderId(orderId.toString());
                taskRequest.setTaskType("STITCH_QUALITY");
                taskRequest.setImageUrl("https://manufacturing.example.com/order/" + orderId + "/image");
                taskRequest.setTimestamp(Instant.now());
                
                try {
                    String taskRequestJson = objectMapper.writeValueAsString(taskRequest);
                    rabbitTemplate.convertAndSend(RabbitMQConfig.GATEWAY_TASK_QUEUE, taskRequestJson);
                    logger.info("Sent task request to gateway: {}", taskRequestJson);
                } catch (Exception e) {
                    logger.error("Failed to send task request to gateway", e);
                }

                // Simulate quality check result (in real implementation, this would come from gateway)
                boolean passed = new Random().nextInt(100) < 80;
                payload.put("message", passed ? "checking succeeded" : "checking failed");
            } else {
                payload.put("message", "checking synced by twin");
            }

            String jsonMessage = objectMapper.writeValueAsString(payload);
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, jsonMessage); 
            logger.info("Sending checking message: {}", jsonMessage);

            Map<String, Object> results = new HashMap<>();
            results.put("status", "confirmed");
            manager.completeWorkItem(workItem.getId(), results);

        } catch (Exception e) {
            logger.error("Failed to execute CheckingTwin handler for orderId={}", orderId, e);
            manager.abortWorkItem(workItem.getId());
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        manager.abortWorkItem(workItem.getId());
    }
}
```

### Step 5: Add Gateway Response Consumer

Create `redcollar-twin-service/src/main/java/com/redcollar/twin/service/messaging/GatewayResponseConsumer.java`:

```java
package com.redcollar.twin.service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.twin.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GatewayResponseConsumer {

    private static final Logger logger = LoggerFactory.getLogger(GatewayResponseConsumer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = "redcollar.tasks.responses")
    public void receive(
            String message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag
    ) {
        try {
            Map<String, Object> result = objectMapper.readValue(message, Map.class);
            
            String orderId = (String) result.get("orderId");
            String pluginName = (String) result.get("pluginName");
            String status = (String) result.get("status");
            Double confidence = (Double) result.get("confidence");
            
            logger.info("Received gateway response: orderId={}, plugin={}, status={}, confidence={}", 
                       orderId, pluginName, status, confidence);
            
            // Here you can add logic to handle the ML analysis results
            // For example, update the order status based on the quality check result
            
            channel.basicAck(tag, false);

        } catch (Exception e) {
            logger.error("Failed to process gateway response", e);
            try {
                channel.basicReject(tag, false);
            } catch (Exception ex) {
                logger.error("Failed to reject message", ex);
            }
        }
    }
}
```

### Step 6: Update Twin Service RabbitMQ Config

Add to `redcollar-twin-service/src/main/java/com/redcollar/twin/config/RabbitMQConfig.java`:

```java
// Add this bean for gateway response queue
@Bean
public Queue gatewayResponseQueue() {
    return new Queue("redcollar.tasks.responses", true);
}
```

## Testing the Integration

### Step 1: Start All Services

```bash
# Start RabbitMQ (if not already running)
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

# Start Manufacturing Service
cd redcollar-manuf-service && mvn spring-boot:run

# Start Twin Service
cd redcollar-twin-service && mvn spring-boot:run

# Start Gateway Service
cd redcollar-gateway-service && mvn spring-boot:run
```

### Step 2: Trigger a Quality Check

1. Create an order through the manufacturing service
2. Complete the stitching process
3. The twin service will randomly select 10% of orders for quality checking
4. When selected, the twin service will send a `TaskRequest` to the gateway
5. The gateway will process the request through its plugins
6. Results will be sent back to the twin service

### Step 3: Monitor the Flow

Check the logs of each service:

```bash
# Manufacturing Service logs
tail -f redcollar-manuf-service/logs/application.log

# Twin Service logs  
tail -f redcollar-twin-service/logs/application.log

# Gateway Service logs
tail -f redcollar-gateway-service/logs/application.log
```

## Expected Message Flow

1. **Manufacturing Service** → `twin_mq` → **Twin Service**
   ```json
   {"orderId": "123", "processId": "456", "message": "checking need to be done by twin"}
   ```

2. **Twin Service** → `redcollar.tasks` → **Gateway Service**
   ```json
   {"orderId": "123", "taskType": "STITCH_QUALITY", "imageUrl": "...", "timestamp": "..."}
   ```

3. **Gateway Service** → `redcollar.tasks.responses` → **Twin Service**
   ```json
   {"orderId": "123", "pluginName": "StitchQualityPlugin", "status": "PASS", "confidence": 0.85, ...}
   ```

4. **Twin Service** → `manuf_mq` → **Manufacturing Service**
   ```json
   {"orderId": "123", "processId": "456", "message": "checking succeeded"}
   ```

## Benefits of This Integration

1. **Real ML Processing**: Replace random quality checks with actual ML analysis
2. **Extensible**: Easy to add new ML plugins for different quality checks
3. **Monitoring**: All quality checks are logged to InfluxDB for analytics
4. **Real-time**: Results are streamed via SSE for real-time monitoring
5. **Scalable**: Gateway service can be scaled independently

## Next Steps

1. **Implement Real ML Models**: Replace random simulation with actual ML models
2. **Add More Quality Checks**: Implement plugins for other manufacturing steps
3. **Add Image Processing**: Integrate with camera systems for real-time image capture
4. **Add Alerting**: Implement alerts for failed quality checks
5. **Add Analytics**: Create dashboards for quality metrics and trends 