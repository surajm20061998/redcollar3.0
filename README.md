# RedCollar
This project was developed as part of the NYU CSCI-GA 3812 course,instructed by Prof. Franchitti and Joanna Gilberti. The project was completed by Suraj Mishra.

## Business Logic
<img src="./assets/GarmentProcessDiagram_v1.2.png" width="30%" />

## Process Models
<img src="./assets/ManufAndTwin_Processes.png" width="30%" />

## Project Architecture
<img src="./assets/RedCollarArchitecture.png" width="30%" />

### Backend Services
- `redcollar-model`: Storing database models, shared by `redcollar-manuf-service` and `redcollar-twin-service`.
- `redcollar-manuf-service`: Java code to support business manufacturing process files in `redcollar-manuf-kjar`. 
- `redcollar-twin-service`: Java code to support business digital twin process files in `redcollar-twin-kjar`.

### Business Process Management Models
- `redcollar-manuf-kjar`: Manufacturing process definitions (BPMN, business rules).
- `redcollar-twin-kjar`: Digital twin process definitions (BPMN, ML-driven checks).

### UI for factory workers
- `redcollar-portal`: **Spring MVC** Web Portal, used by factory workers to manage orders.

## Messaging & Workflow
RabbitMQ is used for asynchronous event processing.
jBPM executes workflows for manufacturing and digital twin simulations.

## Getting Started
1. Clone the Repository
```bash
git clone ssh://robothonwebproj@208.109.36.23/home/robothonwebproj/RedCollar/redcollar/.git
cd redcollar
```

2. Start Services
```bash
cd redcollar-model && mvn clean install
cd redcollar-manuf-service && mvn clean install && mvn spring-boot:run
cd redcollar-twin-service && mvn clean install && mvn spring-boot:run
```
