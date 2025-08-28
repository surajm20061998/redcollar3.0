# RedCollar Gateway Service

**Middleware integration layer** between your existing JBPM-powered "twin" backend and any front-end client (AR/VR, web portal, etc.).  
This service subscribes to task events, executes a set of "plugins" (ML analyzers, telemetry loggers, analytics engines), and exposes clean REST/SSE endpoints for downstream UIs.

---

## 📖 Table of Contents

1. [Overview](#overview)
2. [Architecture & Message Flow](#architecture--message-flow)
3. [API Endpoints](#api-endpoints)
4. [Message Formats](#message-formats)
5. [Plugin Framework](#plugin-framework)
6. [Getting Started](#getting-started)
7. [Testing & Monitoring](#testing--monitoring)
8. [Troubleshooting](#troubleshooting)

---

## Overview

The RedCollar Gateway Service acts as a **message processing pipeline** that:

- **Consumes** task requests from RabbitMQ queues
- **Processes** images through ML plugins and analytics
- **Publishes** results back to response queues
- **Streams** real-time results via Server-Sent Events (SSE)
- **Provides** REST APIs for status queries

### Key Features

- ✅ **Message Queue Processing** - Consumes from `redcollar.tasks` queue
- ✅ **Plugin Architecture** - Extensible ML and analytics plugins
- ✅ **Real-time Streaming** - SSE endpoints for live updates
- ✅ **Duplicate Prevention** - Prevents infinite message loops
- ✅ **Error Handling** - Robust error handling and message acknowledgment
- ✅ **Monitoring** - Built-in status monitoring and queue management

---

## Architecture & Message Flow

### High-Level Architecture

```plaintext
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Other Service │───▶│   RabbitMQ      │───▶│  Gateway        │
│   (Producer)    │    │   redcollar.tasks│    │  Service        │
└─────────────────┘    └─────────────────┘    └─────────┬───────┘
                                                        │
                                                        ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   AR/VR Client  │◀───│   SSE Stream    │◀───│  Plugin Manager │
│   Web Portal    │    │   /api/stream   │    │  (ML/Analytics) │
└─────────────────┘    └─────────────────┘    └─────────┬───────┘
                                                        │
                                                        ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Response      │◀───│   RabbitMQ      │◀───│  Response       │
│   Consumer      │    │   redcollar.tasks│    │  Publisher      │
│   (Other Service)│   │   .responses     │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Detailed Message Flow

#### 1. **Message Consumption**
```java
// RequestConsumer receives messages from redcollar.tasks queue
@RabbitListener(queues = "redcollar.tasks")
public void receive(String message, Channel channel, long tag) {
    // 1. Parse TaskRequest JSON
    // 2. Check for duplicates (prevents infinite loops)
    // 3. Create TaskContext
    // 4. Process through plugins
    // 5. Acknowledge message
}
```

#### 2. **Plugin Processing**
```java
// PluginManager executes all matching plugins
public List<PluginResult> executePlugins(TaskContext context) {
    return plugins.stream()
        .filter(p -> p.supports(context))  // Only run relevant plugins
        .map(p -> p.analyze(context))      // Execute plugin logic
        .collect(Collectors.toList());
}
```

#### 3. **Response Publishing**
```java
// ResponsePublisher sends results to redcollar.tasks.response exchange
public void publish(PluginResult result) {
    String payload = objectMapper.writeValueAsString(result);
    rabbitTemplate.convertAndSend(
        "redcollar.tasks.response",  // Exchange
        result.getOrderId(),         // Routing key
        payload                      // JSON payload
    );
}
```

#### 4. **Response Consumption**
```java
// ResponseConsumer processes response messages
@RabbitListener(queues = "redcollar.tasks.responses")
public void receive(String message, Channel channel, long tag) {
    // 1. Parse PluginResult JSON
    // 2. Log/process the result
    // 3. Acknowledge message
}
```

---

## API Endpoints

### 1. **Stream Results (SSE)**
**GET** `/api/stream/stitch`

Streams real-time plugin results as Server-Sent Events.

```bash
curl -N http://localhost:8090/api/stream/stitch
```

**Response Format:**
```
data: {"orderId":"X123","pluginName":"StitchQualityPlugin","status":"PASS","confidence":0.95,"processedAt":"2025-07-30T20:30:01Z","remarks":"Stitch OK"}

data: {"orderId":"X123","pluginName":"InfluxDbPlugin","status":"LOGGED","confidence":0.0,"processedAt":"2025-07-30T20:30:01Z","remarks":"Logged to InfluxDB"}
```

### 2. **Demo Image Analysis**
**POST** `/api/demo/analyze`

Analyzes an uploaded image using DJL ResNet50 model.

```bash
curl -X POST http://localhost:8090/api/demo/analyze \
  -F "file=@stitch.jpg"
```

**Response:**
```json
{
  "label": "loose_thread",
  "confidence": 0.87
}
```

### 3. **Health Check**
**GET** `/actuator/health`

Returns service health status.

```bash
curl http://localhost:8090/actuator/health
```

**Response:**
```json
{
  "status": "UP"
}
```

---

## Message Formats

### Task Request (Input Message)

**Queue:** `redcollar.tasks`

**JSON Format:**
```json
{
  "orderId": "string",           // Unique order identifier
  "taskType": "STITCH_QUALITY",  // Type of analysis to perform
  "imageUrl": "string",          // URL to the image to process
  "timestamp": "ISO8601 string"  // e.g., "2025-07-30T20:30:00Z"
}
```

**Example:**
```json
{
  "orderId": "X123",
  "taskType": "STITCH_QUALITY",
  "imageUrl": "https://example.com/sample.jpg",
  "timestamp": "2025-07-30T20:30:00Z"
}
```

### Plugin Result (Output Message)

**Queue:** `redcollar.tasks.responses`

**JSON Format:**
```json
{
  "orderId": "string",           // Original order ID
  "pluginName": "string",        // Name of the plugin that processed
  "status": "string",            // PASS, FAIL, LOGGED, etc.
  "confidence": number,          // Confidence score (0.0 to 1.0)
  "processedAt": "ISO8601 string", // When the result was generated
  "remarks": "string"            // Additional details or comments
}
```

**Example:**
```json
{
  "orderId": "X123",
  "pluginName": "StitchQualityPlugin",
  "status": "PASS",
  "confidence": 0.95,
  "processedAt": "2025-07-30T20:30:01Z",
  "remarks": "Stitch quality meets standards"
}
```

---

## Plugin Framework

### Plugin Interface

```java
public interface Plugin {
    boolean supports(TaskContext context);  // Should this plugin run?
    PluginResult analyze(TaskContext context);  // Execute plugin logic
}
```

### Available Plugins

#### 1. **StitchQualityPlugin** (`plugin/ml/`)
- **Purpose:** Analyzes stitch quality using ML
- **Supports:** `taskType = "STITCH_QUALITY"`
- **Output:** PASS/FAIL with confidence score

#### 2. **InfluxDbPlugin** (`plugin/timeseries/`)
- **Purpose:** Logs all events to InfluxDB
- **Supports:** All events with valid `taskType`
- **Output:** LOGGED status

#### 3. **DefectTrendPlugin** (`plugin/analytics/`)
- **Purpose:** Analytics and trend detection
- **Supports:** `taskType = "TREND_ANALYTICS"`
- **Output:** Analytics results

### Adding New Plugins

1. **Create Plugin Class:**
```java
@Component
public class YourPlugin implements Plugin {
    @Override
    public boolean supports(TaskContext context) {
        return "YOUR_TASK_TYPE".equals(context.getTaskType());
    }
    
    @Override
    public PluginResult analyze(TaskContext context) {
        // Your processing logic here
        return new PluginResult(
            context.getOrderId(),
            "YourPlugin",
            "SUCCESS",
            0.95,
            Instant.now(),
            "Your analysis complete"
        );
    }
}
```

2. **Place in appropriate package:**
   - `plugin/ml/` for ML models
   - `plugin/analytics/` for analytics
   - `plugin/timeseries/` for logging

---

## Getting Started

### Prerequisites

- **Java 8+**
- **Maven 3.8+**
- **RabbitMQ** (running on localhost:5672)
- **InfluxDB v2** (optional, for logging)
- **MySQL** (optional, for persistence)

### Installation & Setup

#### 1. **Clone Repository**
```bash
git clone <repository-url>
cd redcollar-gateway-service
```

#### 2. **Configure Application**
Edit `src/main/resources/application.properties`:

```properties
# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# InfluxDB Configuration (optional)
influxdb.url=http://localhost:8086
influxdb.token=your-token
influxdb.org=your-org
influxdb.bucket=your-bucket

# Server Configuration
server.port=8090
```

#### 3. **Build Application**
```bash
mvn clean compile
```

#### 4. **Start Application**
```bash
mvn spring-boot:run
```

#### 5. **Verify Startup**
```bash
curl http://localhost:8090/actuator/health
```

### Testing the Service

#### 1. **Send Test Message**
```bash
# Using the provided test script
./test_single_message.sh

# Or manually with rabbitmqadmin
rabbitmqadmin publish \
  routing_key=redcollar.tasks \
  payload='{
    "orderId":"TEST-001",
    "taskType":"STITCH_QUALITY",
    "imageUrl":"https://example.com/sample.jpg",
    "timestamp":"2025-07-30T20:30:00Z"
  }'
```

#### 2. **Monitor Results**
```bash
# Stream results via SSE
curl -N http://localhost:8090/api/stream/stitch

# Check queue status
rabbitmqadmin list queues name messages_ready messages_unacknowledged
```

#### 3. **Test Demo Endpoint**
```bash
# Upload and analyze an image
curl -X POST http://localhost:8090/api/demo/analyze \
  -F "file=@path/to/your/image.jpg"
```

---

## Testing & Monitoring

### Status Check Script

Use the provided status check script:

```bash
./check_status.sh
```

**Output:**
```
=== RedCollar Gateway Service Status ===

1. Server Status:
   ✅ Server is running on port 8090

2. RabbitMQ Queue Status:
+---------------------------+----------------+-------------------------+
|           name            | messages_ready | messages_unacknowledged |
+---------------------------+----------------+-------------------------+
| redcollar.tasks           | 0              | 0                       |
| redcollar.tasks.responses | 0              | 0                       |
+---------------------------+----------------+-------------------------+

3. Message Flow Check:
   ✅ Application is working correctly
   ✅ No infinite message loop detected
   ✅ Messages are being processed normally

=== Status Check Complete ===
```

### Queue Management Scripts

#### Clear Queues
```bash
./clear_rabbitmq_queues.sh
```

#### Test Single Message
```bash
./test_single_message.sh
```

### Monitoring Commands

#### Check Queue Status
```bash
rabbitmqadmin list queues name messages_ready messages_unacknowledged
```

#### Monitor Message Flow
```bash
# Watch for new messages
rabbitmqadmin get queue=redcollar.tasks

# Watch response messages
rabbitmqadmin get queue=redcollar.tasks.responses
```

---

## Troubleshooting

### Common Issues

#### 1. **Infinite Message Loop**
**Symptoms:** Queue messages keep accumulating
**Solution:** 
- Check for duplicate message processing
- Verify message acknowledgment
- Use `./clear_rabbitmq_queues.sh` to reset

#### 2. **Application Won't Start**
**Symptoms:** Bean definition conflicts
**Solution:**
- Check for duplicate plugin classes
- Verify package structure
- Clean and rebuild: `mvn clean compile`

#### 3. **Messages Not Being Processed**
**Symptoms:** Messages stuck in queue
**Solution:**
- Check RabbitMQ connection
- Verify consumer is running
- Check application logs for errors

#### 4. **Plugin Not Executing**
**Symptoms:** Plugin not appearing in results
**Solution:**
- Verify `@Component` annotation
- Check `supports()` method logic
- Ensure plugin is in correct package

### Debug Commands

#### Check Application Logs
```bash
# View real-time logs
tail -f logs/application.log
```

#### Test RabbitMQ Connection
```bash
# Check RabbitMQ status
rabbitmqadmin list connections
```

#### Verify Plugin Loading
```bash
# Check if plugins are loaded
curl http://localhost:8090/actuator/health
```

### Performance Tuning

#### Queue Configuration
- **Max Queue Size:** 1000 messages (configurable)
- **Overflow Policy:** Drop oldest messages
- **Acknowledgment Mode:** Manual acknowledgment

#### Plugin Optimization
- **Parallel Processing:** Plugins run in parallel
- **Duplicate Prevention:** 5-second duplicate detection
- **Memory Management:** Automatic cleanup of processed messages

---

## Integration Guide for Other Services

### How Other Services Can Use This Gateway

#### 1. **Sending Tasks for Processing**

Other services should publish messages to the `redcollar.tasks` queue:

```java
// Example: Publishing a task from another service
@Autowired
private RabbitTemplate rabbitTemplate;

public void sendTaskForProcessing(String orderId, String taskType, String imageUrl) {
    TaskRequest request = new TaskRequest(orderId, taskType, imageUrl, Instant.now());
    String jsonPayload = objectMapper.writeValueAsString(request);
    
    rabbitTemplate.convertAndSend("redcollar.tasks", jsonPayload);
}
```

#### 2. **Consuming Results**

Other services can consume results from the `redcollar.tasks.responses` queue:

```java
@RabbitListener(queues = "redcollar.tasks.responses")
public void handleResult(String message) {
    PluginResult result = objectMapper.readValue(message, PluginResult.class);
    // Process the result
    System.out.println("Received result: " + result.getPluginName() + " - " + result.getStatus());
}
```

#### 3. **Streaming Results**

For real-time updates, connect to the SSE stream:

```javascript
// JavaScript example
const eventSource = new EventSource('http://localhost:8090/api/stream/stitch');
eventSource.onmessage = function(event) {
    const result = JSON.parse(event.data);
    console.log('Received result:', result);
};
```

### Message Flow Summary

1. **Producer Service** → Publishes to `redcollar.tasks`
2. **Gateway Service** → Consumes, processes, publishes to `redcollar.tasks.responses`
3. **Consumer Service** → Consumes from `redcollar.tasks.responses`
4. **UI Clients** → Connect to `/api/stream/stitch` for real-time updates

---

## Future Enhancements

- 🔌 **Additional ML Models** - More sophisticated image analysis
- 📊 **Advanced Analytics** - Trend detection, KPI calculations
- 🔔 **Notification System** - Email/Slack alerts for failures
- 🔒 **Security** - OAuth2/JWT authentication
- 📦 **Containerization** - Docker and Kubernetes deployment
- ⚡ **Performance** - Load testing and optimization
- 📈 **Monitoring** - Prometheus metrics and Grafana dashboards

---

**RedCollar Gateway Service** - Your unified middleware for ML-powered image processing and real-time analytics! 🚀
