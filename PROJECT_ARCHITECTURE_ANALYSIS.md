# RedCollar Project Architecture Analysis

## Project Overview

RedCollar is a manufacturing process management system that implements a digital twin architecture for garment manufacturing. The system consists of multiple microservices that communicate through RabbitMQ messaging and use jBPM for workflow management.

## System Architecture

### Core Services

1. **redcollar-manuf-service**: Manufacturing process management
2. **redcollar-twin-service**: Digital twin simulation and quality control
3. **redcollar-gateway-service**: AI/ML processing gateway with plugin architecture
4. **redcollar-portal**: Web UI for factory workers
5. **redcollar-model**: Shared data models and repositories

### Business Process Management (BPM)

- **redcollar-manuf-kjar**: Manufacturing process definitions (BPMN)
- **redcollar-twin-kjar**: Digital twin process definitions (BPMN)

## Message Flow Analysis

### 1. Manufacturing Service → Twin Service Communication

**Queue Configuration:**
- **Manufacturing Service**: `twin_mq` queue, `manuf.ex` exchange, `manuf.to.twin` routing key
- **Twin Service**: `manuf_mq` queue, `twin.ex` exchange, `twin.to.manuf` routing key

**Message Format from Manufacturing Service:**
```json
{
  "orderId": "123",
  "processId": "456",
  "message": "task_name done"
}
```

**What Manufacturing Service Sends:**

The manufacturing service sends messages to the twin service for various manufacturing tasks:

1. **Order Verification**: `"order verified"`
2. **Sampling**: `"sampling done"`
3. **Laying**: `"laying done"`
4. **Marking**: `"marking done"`
5. **Cutting**: `"cutting done"`
6. **Stitching**: `"stitching done"`
7. **Checking**: `"checking done"` or `"checking need to be done by twin"`
8. **Pressing**: `"pressing done"`
9. **Packaging**: `"packaging done"`
10. **Shipping**: `"shipping done"`

**Special Case for Checking:**
- 10% of checking tasks are randomly selected for twin inspection
- If selected: `"checking need to be done by twin"`
- If not selected: `"checking done"`

### 2. Twin Service → Manufacturing Service Communication

**Response Messages from Twin Service:**
```json
{
  "orderId": "123",
  "processId": "456",
  "message": "task_name synced by twin"
}
```

**Quality Control Responses:**
- `"checking succeeded"` - Quality check passed
- `"checking failed"` - Quality check failed, return to stitching

### 3. Gateway Service Integration

**Gateway Service Queue Configuration:**
- **Task Request Queue**: `redcollar.tasks`
- **Task Response Queue**: `redcollar.tasks.responses`
- **Task Response Exchange**: `redcollar.tasks.response`

**TaskRequest Message Format:**
```json
{
  "orderId": "123",
  "taskType": "STITCH_QUALITY",
  "imageUrl": "https://example.com/image.jpg",
  "timestamp": "2024-01-01T12:00:00Z"
}
```

**PluginResult Response Format:**
```json
{
  "orderId": "123",
  "pluginName": "StitchQualityPlugin",
  "status": "PASS",
  "confidence": 0.85,
  "processedAt": "2024-01-01T12:00:01Z",
  "remarks": "Stitch OK"
}
```

## Gateway Service Plugin Architecture

### Available Plugins

1. **StitchQualityPlugin** (`STITCH_QUALITY` task type)
   - Analyzes stitch quality using ML
   - Returns PASS/FAIL with confidence score
   - Currently uses random simulation

2. **DefectTrendPlugin** (`TREND_ANALYTICS` task type)
   - Analyzes defect trends
   - Currently not implemented

3. **InfluxDbPlugin** (All task types)
   - Logs all tasks to InfluxDB time-series database
   - Used for monitoring and analytics

### Plugin Processing Flow

1. **Message Reception**: `RequestConsumer` receives TaskRequest from `redcollar.tasks` queue
2. **Duplicate Detection**: Prevents processing duplicate messages within 5 seconds
3. **Context Creation**: Creates `TaskContext` from TaskRequest
4. **Plugin Execution**: `PluginManager` executes all applicable plugins
5. **Result Publishing**: Results are published to `redcollar.tasks.responses` queue
6. **Streaming**: Results are also streamed via SSE for real-time updates

## Current Integration Gap

**Important Finding**: The gateway service is currently **NOT** integrated with the manufacturing or twin services. The `redcollar.tasks` queue is empty because:

1. **No Service Sends to Gateway**: Neither the manufacturing service nor twin service sends messages to the gateway's task queue
2. **Manual Testing Only**: The gateway service can only be tested through:
   - Direct API calls to `/api/demo/analyze` endpoint
   - Manual message injection to the queue

## Recommended Integration Strategy

### Option 1: Twin Service Integration
Modify the twin service to send quality control tasks to the gateway:

```java
// In CheckingHandler.java
if (Boolean.TRUE.equals(selectedForChecking)) {
    // Send to gateway for ML analysis
    TaskRequest taskRequest = new TaskRequest();
    taskRequest.setOrderId(orderId.toString());
    taskRequest.setTaskType("STITCH_QUALITY");
    taskRequest.setImageUrl("https://manufacturing.example.com/order/" + orderId + "/image");
    taskRequest.setTimestamp(Instant.now());
    
    // Send to gateway queue
    rabbitTemplate.convertAndSend("redcollar.tasks", objectMapper.writeValueAsString(taskRequest));
}
```

### Option 2: Manufacturing Service Integration
Add quality control triggers in the manufacturing service:

```java
// In StitchingNotifyTwinService.java
if (qualityChecked != null && qualityChecked) {
    // Send to gateway for additional ML analysis
    TaskRequest taskRequest = new TaskRequest();
    taskRequest.setOrderId(order.getId().toString());
    taskRequest.setTaskType("STITCH_QUALITY");
    taskRequest.setImageUrl("https://manufacturing.example.com/order/" + order.getId() + "/image");
    taskRequest.setTimestamp(Instant.now());
    
    // Send to gateway queue
    rabbitTemplate.convertAndSend("redcollar.tasks", objectMapper.writeValueAsString(taskRequest));
}
```

## System Dependencies

### External Services
- **RabbitMQ**: Message broker for inter-service communication
- **jBPM**: Business process management engine
- **InfluxDB**: Time-series database for analytics
- **MySQL**: Primary database for orders and process mappings

### Internal Dependencies
- **Spring Boot**: Application framework
- **Spring AMQP**: RabbitMQ integration
- **DJL (Deep Java Library)**: Machine learning framework
- **Lombok**: Code generation for models

## Deployment Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Portal    │    │   Manufacturing │    │   Digital Twin  │
│   (Spring MVC)  │    │   Service       │    │   Service       │
└─────────────────┘    └─────────┬───────┘    └─────────┬───────┘
                                 │                      │
                                 ▼                      ▼
                        ┌─────────────────┐    ┌─────────────────┐
                        │   RabbitMQ      │    │   jBPM Engine   │
                        │   (Messaging)   │    │   (Workflows)   │
                        └─────────────────┘    └─────────────────┘
                                 │
                                 ▼
                        ┌─────────────────┐
                        │   Gateway       │
                        │   Service       │
                        │   (AI/ML)       │
                        └─────────────────┘
```

## Key Insights

1. **Modular Design**: The system uses a clean separation between manufacturing processes and digital twin simulation
2. **Plugin Architecture**: The gateway service is designed for extensible AI/ML processing
3. **Quality Control**: 10% of checking tasks are randomly selected for twin inspection
4. **Real-time Processing**: The gateway service supports real-time streaming of results
5. **Integration Opportunity**: The gateway service is ready for integration but not currently connected

## Next Steps for Integration

1. **Choose Integration Point**: Decide whether to integrate at manufacturing or twin service level
2. **Add Message Producers**: Implement TaskRequest message sending in the chosen service
3. **Configure Routing**: Ensure proper queue routing between services
4. **Test Integration**: Verify end-to-end message flow
5. **Add Error Handling**: Implement proper error handling and retry mechanisms
6. **Monitor Performance**: Add monitoring for message processing and plugin execution times 