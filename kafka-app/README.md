# Spring Boot Kafka Producer & Consumer

A minimal but production-ready Spring Boot app demonstrating Kafka producer and consumer with Docker.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│  Docker Network: kafka-net                                  │
│                                                             │
│  ┌──────────────┐    ┌──────────────┐   ┌───────────────┐  │
│  │  Zookeeper   │───▶│    Kafka     │◀──│   Kafka UI    │  │
│  │  port: 2181  │    │  port: 9092  │   │  port: 8090   │  │
│  └──────────────┘    └──────┬───────┘   └───────────────┘  │
│                             │                               │
│                    ┌────────▼────────┐                      │
│                    │  kafka-app      │                      │
│                    │  port: 8080     │                      │
│                    │                 │                      │
│                    │  ┌───────────┐  │                      │
│                    │  │ Producer  │  │                      │
│                    │  └─────┬─────┘  │                      │
│                    │        │ orders │                      │
│                    │  ┌─────▼─────┐  │                      │
│                    │  │ Consumer  │  │                      │
│                    │  └───────────┘  │                      │
│                    └─────────────────┘                      │
└─────────────────────────────────────────────────────────────┘
```

## Quick Start

### Prerequisites
- Docker & Docker Compose installed
- Port 8080, 8090, 9092, 29092 available

### Run everything

```bash
# Build and start all services
docker compose up --build

# Or run in background
docker compose up --build -d

# View logs
docker compose logs -f kafka-app
```

### Tear down

```bash
docker compose down -v   # -v removes volumes too
```

---

## API Endpoints

### Publish a single order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Laptop",
    "quantity": 2,
    "price": 999.99
  }'
```

### Publish bulk orders (default: 5)
```bash
curl -X POST "http://localhost:8080/api/orders/bulk?count=10"
```

### View consumed orders
```bash
curl http://localhost:8080/api/orders/received
```

### Health check
```bash
curl http://localhost:8080/actuator/health
```

---

## Kafka UI

Open **http://localhost:8090** in your browser to:
- Browse topics and messages
- Monitor consumer group lag
- View partition distribution

---

## Configuration (environment variables)

| Variable                | Default           | Description                    |
|-------------------------|-------------------|--------------------------------|
| `KAFKA_BOOTSTRAP_SERVERS` | `kafka:9092`    | Kafka broker address           |
| `KAFKA_TOPIC`           | `orders`          | Topic name                     |
| `KAFKA_CONSUMER_GROUP`  | `kafka-app-group` | Consumer group ID              |

---

## Project Structure

```
src/
└── main/
    ├── java/com/example/kafka/
    │   ├── KafkaApplication.java       # Entry point
    │   ├── config/
    │   │   └── KafkaTopicConfig.java   # Auto-creates topic on startup
    │   ├── model/
    │   │   └── Order.java              # Message payload (JSON)
    │   ├── producer/
    │   │   ├── OrderProducer.java      # KafkaTemplate wrapper
    │   │   └── OrderController.java    # REST API
    │   └── consumer/
    │       └── OrderConsumer.java      # @KafkaListener
    └── resources/
        └── application.yml
```

## Local dev (without Docker)

Start Kafka separately, then:

```bash
./mvnw spring-boot:run \
  -Dspring-boot.run.arguments="--KAFKA_BOOTSTRAP_SERVERS=localhost:29092"
```
