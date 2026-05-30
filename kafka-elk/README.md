# Spring Boot Kafka + ELK Stack

A production-ready Spring Boot app with Kafka Producer/Consumer and full ELK (Elasticsearch + Logstash + Kibana) log monitoring.

## Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│  Docker Network: kafka-elk-net                                       │
│                                                                      │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────────────────┐  │
│  │  Zookeeper  │───▶│    Kafka    │◀───│       Kafka UI          │  │
│  │  port: 2181 │    │  port: 9092 │    │       port: 8090        │  │
│  └─────────────┘    └──────┬──────┘    └─────────────────────────┘  │
│                            │                                         │
│                   ┌────────▼────────┐                               │
│                   │   kafka-elk-app     │                               │
│                   │   port: 8080    │                               │
│                   │                 │                               │
│                   │  ┌───────────┐  │                               │
│                   │  │ Producer  │  │                               │
│                   │  └─────┬─────┘  │                               │
│                   │        │ orders │                               │
│                   │  ┌─────▼─────┐  │                               │
│                   │  │ Consumer  │  │                               │
│                   │  └───────────┘  │                               │
│                   └────────┬────────┘                               │
│                            │ JSON logs (TCP :5000)                  │
│                   ┌────────▼────────┐                               │
│                   │    Logstash     │                               │
│                   │   port: 5000    │                               │
│                   └────────┬────────┘                               │
│                            │                                         │
│                   ┌────────▼────────┐    ┌─────────────────────┐   │
│                   │ Elasticsearch   │◀───│      Kibana          │   │
│                   │   port: 9200    │    │     port: 5601       │   │
│                   └─────────────────┘    └─────────────────────┘   │
└──────────────────────────────────────────────────────────────────────┘
```

## Services

| Service         | Port  | Description                              |
|-----------------|-------|------------------------------------------|
| kafka-elk-app       | 8080  | Spring Boot Producer & Consumer REST API |
| Kafka UI        | 8090  | Browse topics, messages, consumer lag    |
| Zookeeper       | 2181  | Kafka coordination                       |
| Kafka           | 9092  | Message broker                           |
| Logstash        | 5000  | Receives JSON logs from Spring Boot      |
| Elasticsearch   | 9200  | Stores and indexes all logs              |
| Kibana          | 5601  | Log visualization and search             |

---

## Quick Start

### Prerequisites
- Docker & Docker Compose installed
- At least **4GB RAM** allocated to Docker (ELK is memory-hungry)
- Ports 8080, 8090, 5601, 9200, 9092, 5000 available

### Run everything
```bash
docker compose up --build
```

Wait ~2 minutes for all services to become healthy, then access:
- **App:** http://localhost:8080/actuator/health
- **Kafka UI:** http://localhost:8090
- **Kibana:** http://localhost:5601

### Stop everything
```bash
docker compose down          # keep volumes (Elasticsearch data)
docker compose down -v       # remove volumes too (fresh start)
```

---

## Kibana Setup (first time only)

1. Open **http://localhost:5601**
2. Navigate to **Stack Management** (bottom-left gear icon)
3. Go to **Index Management** → confirm `kafka-elk-app-logs-*` index exists
4. Go to **Data Views** → click **Create data view**
   - Name: `kafka-elk-app-logs`
   - Index pattern: `kafka-elk-app-logs-*`
   - Timestamp field: `@timestamp`
5. Click **Save data view to Kibana**
6. Go to **Discover** → select `kafka-elk-app-logs` → logs appear!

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

### Publish bulk orders (generates lots of logs)
```bash
curl -X POST "http://localhost:8080/api/orders/bulk?count=20"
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

## Log Pipeline

```
Spring Boot (logback-spring.xml)
    │
    │  JSON over TCP
    ▼
Logstash :5000  (logstash/pipeline/logstash.conf)
    │  - Parses timestamp
    │  - Tags: kafka-producer, kafka-consumer, error
    ▼
Elasticsearch  →  index: kafka-elk-app-logs-YYYY.MM.dd
    ▼
Kibana :5601
```

### Useful Kibana queries (in Discover)

| Query | What it shows |
|---|---|
| `tags: kafka-producer` | All producer log events |
| `tags: kafka-consumer` | All consumer log events |
| `tags: error` | All error logs |
| `level: ERROR` | Error level logs |
| `message: *OrderId*` | Logs mentioning an order ID |

---

## Project Structure

```
kafka-elk/
├── Dockerfile                          # Multi-stage Maven → JRE build
├── docker-compose.yml                  # All 7 services
├── pom.xml
├── logstash/
│   ├── config/
│   │   └── logstash.yml                # Logstash settings
│   └── pipeline/
│       └── logstash.conf               # Input → Filter → Output pipeline
└── src/main/
    ├── java/com/example/kafka/
    │   ├── KafkaApplication.java
    │   ├── config/KafkaTopicConfig.java
    │   ├── model/Order.java
    │   ├── producer/
    │   │   ├── OrderProducer.java
    │   │   └── OrderController.java
    │   └── consumer/
    │       └── OrderConsumer.java
    └── resources/
        ├── application.yml             # Kafka + Logstash config
        └── logback-spring.xml          # Console + Logstash appenders
```

## Configuration (environment variables)

| Variable                  | Default           | Description               |
|---------------------------|-------------------|---------------------------|
| `KAFKA_BOOTSTRAP_SERVERS` | `kafka:9092`      | Kafka broker address      |
| `KAFKA_TOPIC`             | `orders`          | Topic name                |
| `KAFKA_CONSUMER_GROUP`    | `kafka-elk-app-group` | Consumer group ID         |
| `LOGSTASH_HOST`           | `logstash`        | Logstash hostname         |
| `LOGSTASH_PORT`           | `5000`            | Logstash TCP port         |
| `SPRING_PROFILES_ACTIVE`  | `docker`          | Enables Logstash appender |

---

## Push to Docker Hub

```bash
docker build -t chandanwcc/kafka-elk-app:latest .
docker push chandanwcc/kafka-elk-app:latest
```
