# RedCollar - Smart Manufacturing Process Management System

**RedCollar** is an advanced manufacturing process management system implementing digital twin architecture for garment manufacturing. This project integrates AI/ML capabilities, real-time quality control, and comprehensive workflow orchestration for modern textile production.

*Developed as part of NYU CSCI-GA 3812 course, instructed by Prof. Franchitti and Joanna Gilberti. Project completed by Suraj Mishra.*

---

## 📋 Table of Contents

1. [System Overview](#system-overview)
2. [Architecture](#architecture)
3. [Services & Components](#services--components)
4. [Technology Stack](#technology-stack)
5. [Data Models](#data-models)
6. [Business Processes](#business-processes)
7. [Message Queue Architecture](#message-queue-architecture)
8. [Prerequisites](#prerequisites)
9. [Installation & Setup](#installation--setup)
10. [Development](#development)
11. [Testing](#testing)
12. [Deployment](#deployment)
13. [API Documentation](#api-documentation)

---

## System Overview

RedCollar implements a comprehensive digital twin architecture for garment manufacturing that includes:

- **Real-time Manufacturing Process Management**
- **AI-powered Quality Control with ML plugins**
- **Digital Twin Simulation & Verification**
- **Factory Worker Web Portal**
- **Asynchronous Message Processing**
- **Advanced Analytics & Monitoring**

### Business Logic
<img src="./assets/GarmentProcessDiagram_v1.2.png" width="30%" />

### Process Models
<img src="./assets/ManufAndTwin_Processes.png" width="30%" />

### Project Architecture
<img src="./assets/RedCollarArchitecture.png" width="30%" />

---

## Architecture

### Microservices Architecture
RedCollar follows a distributed microservices architecture with the following core components:

```
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│   Factory Workers   │───▶│   Portal Service    │───▶│   Manufacturing     │
│   (Web Interface)   │    │   (React + Spring)  │    │   Service (jBPM)    │
└─────────────────────┘    └─────────────────────┘    └──────────┬──────────┘
                                                                  │
                                                                  ▼
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│   AI/ML Gateway     │◀───│   RabbitMQ          │◀───│   Digital Twin      │
│   (Plugin System)   │    │   Message Broker    │    │   Service (jBPM)    │
└─────────────────────┘    └─────────────────────┘    └─────────────────────┘
                                     │
                                     ▼
                           ┌─────────────────────┐
                           │   Shared Models     │
                           │   & Repositories    │
                           └─────────────────────┘
```

---

## Services & Components

### 🏭 Core Backend Services

#### `redcollar-manuf-service`
- **Purpose**: Manufacturing process orchestration and workflow management
- **Technology**: Spring Boot 2.7.18 + jBPM 7.74.1 + KIE Server
- **Port**: 8080
- **Features**:
  - Order management and tracking
  - Manufacturing workflow automation
  - Quality control integration
  - RabbitMQ message processing
  - RESTful APIs with Swagger documentation
  - Multi-database support (H2, MySQL, PostgreSQL)

#### `redcollar-twin-service`
- **Purpose**: Digital twin simulation and quality verification
- **Technology**: Spring Boot 2.7.18 + jBPM 7.74.1 + KIE Server
- **Port**: 8090
- **Features**:
  - Digital twin process simulation
  - Quality control automation
  - ML-driven inspection selection (10% random sampling)
  - Integration with Gateway Service
  - Advanced analytics and monitoring

#### `redcollar-gateway-service` ⭐
- **Purpose**: AI/ML processing middleware with extensible plugin architecture
- **Technology**: Spring Boot 2.7.12 + Deep Java Library (DJL) + PyTorch
- **Port**: 8090
- **Features**:
  - **Plugin Framework**: StitchQualityPlugin, InfluxDbPlugin, DefectTrendPlugin
  - **ML Capabilities**: ResNet50 image analysis, CLIP text processing
  - **Real-time Streaming**: Server-Sent Events (SSE) for live updates
  - **Message Processing**: RabbitMQ integration with duplicate prevention
  - **Storage**: MinIO integration for image processing
  - **Monitoring**: InfluxDB time-series logging

### 🎨 Frontend Portal

#### `redcollar-portal`
- **Purpose**: Factory worker web interface for order management
- **Technology**: Spring Boot 2.7.18 + React 18 + Redux Toolkit
- **Port**: 8080
- **Frontend Stack**:
  - **React 18.3.1** with React Router DOM
  - **Redux Toolkit** for state management
  - **Bootstrap 5.3.3** for responsive UI
  - **Chart.js** and **Recharts** for data visualization
  - **Webpack** for build system
  - **Axios** for API communication
- **Features**:
  - Order creation and tracking
  - Real-time status updates via WebSocket
  - Data visualization and analytics
  - Responsive design for factory floor use

### 📦 Shared Components

#### `redcollar-model`
- **Purpose**: Shared data models and JPA repositories
- **Technology**: Spring Boot 2.2.4 + JPA + Lombok
- **Key Models**:
  - `Order`: Complete order entity with measurements and tracking
  - `User`: Customer management with validation
  - `OrderImages`: Image attachment management
  - `OrderStage`: Manufacturing stage enumeration
  - `ProcessMapping`: Workflow mapping definitions

### 📋 Business Process Management (KJAR)

#### `redcollar-manuf-kjar`
- **Purpose**: Manufacturing process definitions and business rules
- **Technology**: BPMN 2.0 + KIE/Drools
- **Contains**: `Manuf.bpmn` - Complete manufacturing workflow
- **Stages**: Order Management → Sampling → Laying → Marking → Cutting → Stitching → Checking → Pressing → Packaging → Shipping

#### `redcollar-twin-kjar`
- **Purpose**: Digital twin process definitions and ML validation
- **Technology**: BPMN 2.0 + KIE/Drools
- **Contains**: `Twin.bpmn` - Digital twin quality control workflow
- **Features**: Intelligent quality checking with ML integration

---

## Technology Stack

### Backend Technologies
- **Java**: 1.8
- **Spring Boot**: 2.7.18
- **jBPM/KIE**: 7.74.1.Final
- **Maven**: 3.8+
- **Databases**: MySQL 8.0, MariaDB, H2 (testing), PostgreSQL
- **Message Queue**: RabbitMQ
- **Security**: Spring Security + JWT
- **Documentation**: Swagger/OpenAPI

### AI/ML Stack
- **Deep Java Library (DJL)**: 0.23.0
- **PyTorch**: 1.11.0
- **Models**: ResNet50, CLIP
- **Image Processing**: Custom stitch quality analysis

### Frontend Technologies
- **React**: 18.3.1
- **Redux**: @reduxjs/toolkit 2.4.0
- **UI Framework**: Bootstrap 5.3.3 + React Bootstrap 2.10.6
- **Charts**: Chart.js 4.4.7 + Recharts 2.14.1
- **Build System**: Webpack 5.74.0
- **CSS Processing**: Sass 1.82.0

### Infrastructure & DevOps
- **Containerization**: Docker support with Fabric8 Maven Plugin
- **Storage**: MinIO for object storage
- **Monitoring**: InfluxDB 6.12.0 for time-series data
- **Development**: Spring Boot DevTools, Hot reload

---

## Data Models

### Order Entity
```java
@Entity
@Table(name = "orders")
public class Order {
    private Long id;
    private String orderNumber;
    private OrderStage currentStage;
    private Long processId;
    private int quantity;
    private String color;
    
    // Size measurements
    private String sizeInternational; // S, M, L, XL, XXL
    private Float sizeUS, sizeEuro;
    private Float sizeChest, sizeCoatLength, sizeSleeve;
    private Float sizeWaist, sizeHips, sizeInseamLength;
    
    // Tracking
    private LocalDate createdDate, lastModifiedDate;
    private String orderStatus, orderStatusMessage;
    
    // Relationships
    @ManyToOne private User customer;
    @OneToOne private OrderImages orderImages;
}
```

### Manufacturing Stages
```java
public enum OrderStage {
    ORDER_MANAGEMENT_INITIALIZATION,
    SAMPLING, LAYING, MARKING, CUTTING,
    STITCHING, CHECKING, PRESSING,
    PACKAGING, SHIPPING
}
```

---

## Business Processes

### Manufacturing Workflow (Manuf.bpmn)
1. **Order Management** - Initialize order processing
2. **Sampling** - Create product samples
3. **Laying** - Fabric layout optimization
4. **Marking** - Pattern marking and cutting guides
5. **Cutting** - Fabric cutting operations
6. **Stitching** - Assembly operations
7. **Checking** - Quality control inspection
8. **Pressing** - Final pressing and finishing
9. **Packaging** - Product packaging
10. **Shipping** - Order fulfillment

### Digital Twin Workflow (Twin.bpmn)
- **Quality Verification**: ML-driven quality checks
- **Process Simulation**: Digital twin validation
- **Smart Sampling**: 10% intelligent selection for detailed inspection
- **Feedback Loop**: Results integration with manufacturing process

---

## Message Queue Architecture

### RabbitMQ Configuration

#### Manufacturing ↔ Twin Communication
```
Manufacturing Service → twin_mq queue → Twin Service
Twin Service → manuf_mq queue → Manufacturing Service
```

#### Gateway Service Integration
```
Twin Service → redcollar.tasks → Gateway Service
Gateway Service → redcollar.tasks.responses → Consumer Services
Gateway Service → /api/stream/stitch → Real-time UI Updates
```

#### Message Formats
```json
// Manufacturing to Twin
{
  "orderId": "123",
  "processId": "456", 
  "message": "stitching done"
}

// Gateway Task Request
{
  "orderId": "X123",
  "taskType": "STITCH_QUALITY",
  "imageUrl": "https://example.com/image.jpg",
  "timestamp": "2024-01-01T12:00:00Z"
}

// Gateway Plugin Response
{
  "orderId": "X123",
  "pluginName": "StitchQualityPlugin",
  "status": "PASS",
  "confidence": 0.95,
  "processedAt": "2024-01-01T12:00:01Z",
  "remarks": "Stitch quality meets standards"
}
```

---

## Prerequisites

### System Requirements
- **Java 8+** (OpenJDK or Oracle JDK)
- **Maven 3.8+**
- **Node.js 16+** and **npm** (for portal frontend)
- **RabbitMQ 3.8+**
- **MySQL 8.0+** or **MariaDB 10.3+**

### Optional Components
- **InfluxDB 2.x** (for analytics and monitoring)
- **MinIO** (for image storage)
- **Docker** (for containerized deployment)

---

## Installation & Setup

### 1. Clone Repository
```bash
git clone ssh://robothonwebproj@208.109.36.23/home/robothonwebproj/RedCollar/redcollar/.git
cd redcollar
```

### 2. Database Setup
```bash
# MySQL setup
CREATE DATABASE redcollar;
CREATE USER 'redcollar'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON redcollar.* TO 'redcollar'@'localhost';
```

### 3. RabbitMQ Setup
```bash
# Install and start RabbitMQ
sudo systemctl start rabbitmq-server
sudo rabbitmq-plugins enable rabbitmq_management

# Access management UI: http://localhost:15672 (guest/guest)
```

### 4. Build Shared Model
```bash
cd redcollar-model
mvn clean install
```

### 5. Build and Start Services

#### Manufacturing Service
```bash
cd redcollar-manuf-service
mvn clean install
mvn spring-boot:run
# Available at: http://localhost:8080
```

#### Twin Service
```bash
cd redcollar-twin-service  
mvn clean install
mvn spring-boot:run
# Available at: http://localhost:8090
```

#### Gateway Service
```bash
cd redcollar-gateway-service
mvn clean install  
mvn spring-boot:run
# Available at: http://localhost:8090
```

#### Portal Service
```bash
cd redcollar-portal
# Build frontend
npm install
npm run build
# Start backend
mvn clean install
mvn spring-boot:run
# Available at: http://localhost:8080
```

---

## Development

### Maven Profiles

#### Database Profiles
```bash
# H2 (default for development)
mvn spring-boot:run

# MySQL
mvn spring-boot:run -Dmysql

# PostgreSQL  
mvn spring-boot:run -Dpostgres
```

#### Docker Profile
```bash
mvn clean install -Ddocker
```

### Frontend Development
```bash
cd redcollar-portal
# Watch mode for development
npm run watch
# Production build
npm run build
```

### Configuration Files

#### application.properties (Services)
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/redcollar
spring.datasource.username=redcollar
spring.datasource.password=password

# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# jBPM Configuration
kieserver.location=http://localhost:8080/rest/server
kieserver.username=kieserver
kieserver.password=kieserver1!
```

---

## Testing

### Unit Tests
```bash
# Run all tests
mvn test

# Run specific service tests
cd redcollar-manuf-service && mvn test
cd redcollar-twin-service && mvn test  
cd redcollar-gateway-service && mvn test
```

### Integration Testing

#### Gateway Service
```bash
cd redcollar-gateway-service
# Test single message processing
./test_single_message.sh
# Check service status
./check_status.sh
```

#### API Testing
- **Manufacturing Service**: http://localhost:8080/swagger-ui.html
- **Twin Service**: http://localhost:8090/swagger-ui.html
- **Gateway Service**: http://localhost:8090/api/demo/analyze

---

## Deployment

### Docker Deployment
```bash
# Build Docker images
mvn clean install -Ddocker

# Start with Docker Compose (if available)
docker-compose up -d
```

### Production Configuration
```bash
# Start with production profiles
java -jar -Dspring.profiles.active=mysql,prod redcollar-manuf-service-1.0-SNAPSHOT.jar
java -jar -Dspring.profiles.active=mysql,prod redcollar-twin-service-1.0-SNAPSHOT.jar
java -jar -Dspring.profiles.active=mysql,prod redcollar-gateway-service-0.0.1-SNAPSHOT.jar
```

### MinIO Setup (Optional)
```bash
# Start MinIO for image storage
docker run -p 9000:9000 -p 9001:9001 \
  -e MINIO_ROOT_USER=admin \
  -e MINIO_ROOT_PASSWORD=password \
  minio/minio server /data --console-address ":9001"
```

---

## API Documentation

### Key Endpoints

#### Manufacturing Service (Port 8080)
- **Swagger UI**: `/swagger-ui.html`
- **Orders API**: `/api/orders`
- **Health Check**: `/actuator/health`

#### Twin Service (Port 8090)  
- **Swagger UI**: `/swagger-ui.html`
- **Process API**: `/api/twin`
- **Health Check**: `/actuator/health`

#### Gateway Service (Port 8090)
- **Real-time Stream**: `/api/stream/stitch` (SSE)
- **Image Analysis**: `/api/demo/analyze` (POST)
- **Health Check**: `/actuator/health`

#### Portal Service (Port 8080)
- **Web Interface**: `/`
- **REST API**: `/api/portal`
- **WebSocket**: `/ws` (real-time updates)

---

## Monitoring & Analytics

### InfluxDB Integration
- **Metrics Collection**: Real-time manufacturing metrics
- **Quality Analytics**: ML plugin results tracking  
- **Performance Monitoring**: Service health metrics

### Real-time Updates
- **SSE Streaming**: Gateway service provides real-time ML results
- **WebSocket**: Portal provides real-time order updates
- **Message Queues**: Asynchronous processing status

---

## Troubleshooting

### Common Issues

1. **Port Conflicts**: Ensure ports 8080, 8090, 5672, 3306 are available
2. **Database Connection**: Check MySQL service and credentials
3. **RabbitMQ**: Verify RabbitMQ is running and accessible
4. **Memory Issues**: Increase JVM heap size with `-Xmx2g`

### Logs
```bash
# Service logs
tail -f logs/application.log

# RabbitMQ logs  
sudo tail -f /var/log/rabbitmq/rabbit@hostname.log
```

---

## Contributing

This project was developed as part of academic coursework. For questions or contributions, please contact the development team.

## License

Academic project - NYU CSCI-GA 3812

---

**RedCollar** - Revolutionizing Manufacturing with Digital Twin Technology and AI-Driven Quality Control 🏭✨
