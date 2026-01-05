# Order Microservice

## Overview
The **Order Microservice** is a Spring Boot application designed to manage order processing within a distributed system. It communicates with other microservices via Apache Kafka, leveraging Spring Cloud Stream for event-driven messaging.

This project is part of the article [Mastering Distributed Transactions: The Saga Pattern](https://medium.com/@liberatoreanita/mastering-distributed-transactions-the-saga-pattern-8b94399298ea) published on Medium by [Anita Liberatore](https://www.linkedin.com/in/anitaliberatore/).

## Features
- **Order Management**: Creates and updates orders based on incoming events.
- **Event-Driven Architecture**: Uses Kafka topics to read and write order-related events.
- **Dockerized Environment**: Runs seamlessly with Docker Compose for local development.
- **Spring Boot**: Simplifies application development with embedded Tomcat and production-ready features.

## Prerequisites
- **Java 17** or higher
- **Maven** (for dependency management). Alternatively you can use the provided `mvnw` wrapper.
- **Docker** and **Docker Compose** (for running Kafka and Zookeeper). Alternatively you can use the Podman tool.
- **Kafka** (via Docker Compose)

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Anita-Liberatore/order-ms-saga-pattern-example.git
cd order-ms-saga-pattern-example
```

### 2. Start Kafka and Zookeeper

The project includes a `docker-compose.yml` file to set up Kafka and Zookeeper easily. It's a prerequisite for running the application.

```bash
# Use Docker Compose to start Kafka and Zookeeper
docker-compose -f docker-compose.yml up -d

# Or use Podman Compose
podman-compose -f docker-compose.yml up -d
```

### 3. Build and Run the Application

```bash
# Using Maven
mvn spring-boot:run

# Or using the Maven Wrapper
./mvnw spring-boot:run
```

### 4. Testing the Application

You can test the application by ingesting order through the REST endpoint. Use the following `curl` command:

```bash
curl -v -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "amount": 100.45,
    "customerId": 1
  }
'
```

The REST endpoint response will include the order details along with its status. Below is an example of a successful response:

```json
{
  "uuid": "07987efa-2198-4b5e-bcc0-97f64382e661",
  "status": "PENDING"
}
```

The application will process the order and update its status based on the payment outcome. If the payment is authorized, the order status will change to `CONFIRMED`. If the payment is rejected, the order status will change to `CANCELLED`.

In order for you to see the changed order status, the Payment Microservice must be running as well. You can find the Payment Microservice repository [here](https://github.com/Anita-Liberatore/payment-ms-saga-pattern-example)

### 5. Stopping Kafka and Zookeeper
```bash
# Use Docker Compose to stop Kafka and Zookeeper
docker-compose -f docker-compose.yml down

# Or use Podman Compose
podman-compose -f docker-compose.yml down
```

## Flow of Order ingestion

A sequence diagram representing the flow of order ingestion is provided below.

```mermaid
flowchart TD
  Client[Client] -->|POST /orders| Controller[OrderController.placeOrder]
  Controller -->|"@RequestBody"| Deserialize[Deserialize JSON -> OrderRequest]
  Deserialize --> Validate[Validate OrderRequest]
  Validate -->|valid| Service[OrderService.createOrder]
  Validate -->|invalid| BadReq[400 Bad Request\nError response]
  Service --> Persist["Persist order (OrderRepository.save)"]
  Persist -->|ok| Saga["Publish event / Start saga (e.g., Kafka)"]
  Persist -->|error| ServerErr[500 Internal Server Error\nError response]
  Saga --> BuildResp[Build OrderResponse]
  BuildResp -->|ok| Response[200 Created with OrderResponse]
```