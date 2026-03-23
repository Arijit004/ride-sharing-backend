# ride-sharing-backend
Event-driven ride-sharing system with distributed tracing, circuit breakers, DLQ handling, and AI-powered RAG service.

A **production-grade, microservices-based ride-sharing backend** built using **Spring Boot, Kafka, Redis, and modern observability stack**.
This project demonstrates **real-world scalable architecture** with event-driven communication, resilience patterns, and full observability.

---

#  Architecture Overview

##  System Design

```
Client
   │
   ▼
API Gateway (Spring Cloud Gateway)
   │
   ├── User Service
   ├── Driver Service
   ├── Ride Service
   ├── Location Service
   ├── RAG AI Service
   │
   ▼
Kafka (Event Bus)
   │
   ▼
Redis + PostgreSQL (PostGIS)
```

---

#  Tech Stack

## Backend

* Java 17
* Spring Boot
* Spring Cloud Gateway
* Spring Security (OAuth2 with Keycloak)

## Data & Messaging

* PostgreSQL + PostGIS (geo queries)
* Redis (caching + geo + locks)
* Kafka (event-driven architecture)

## Observability

* Prometheus (metrics)
* Grafana (dashboards)
* Loki (logs)
* Tempo (distributed tracing)

## Resilience

* Resilience4j (Circuit Breaker, Retry)
* Kafka Retry + Dead Letter Queue (DLQ)

## API Docs

* Swagger (SpringDoc OpenAPI)

## AI

* Ollama-based RAG service

---

#  Microservices

## 1️. API Gateway

* Central entry point
* Routing to services
* Rate limiting
* Circuit breaker + fallback
* Swagger aggregation (single API portal)

---

## 2️. User Service

* User management
* Authentication via Keycloak
* Role-based access (USER / DRIVER)

---

## 3️. Driver Service

* Driver registration & status
* Driver availability management
* Ride assignment logic (nearest driver)

---

## 4️. Ride Service

* Create ride
* Track ride lifecycle
* Handle ride completion/cancellation
* Event producer for Kafka

---

## 5️. Location Service

* Stores driver location (Geo)
* Redis GEO / PostGIS queries
* Nearest driver lookup support

---

## 6️. RAG AI Service

* LLM-powered service using Ollama
* Context-aware responses
* Extensible for chat/help systems

---

# Event-Driven Architecture (Kafka)

## Topics

```
ride-created
driver-assigned
ride-completed
ride-cancelled
```

## Flow

```
Ride Created
   ↓
Kafka Event
   ↓
Driver Service assigns driver
   ↓
DriverAssigned Event
   ↓
Ride Service updates status
```

---

# Kafka Reliability

* Retry topics
* Exponential backoff
* Dead Letter Queue (DLQ)

```
ride-created
   ↓
retry-0 → retry-1 → retry-2
   ↓
DLQ
```

---

# Caching Strategy (Redis)

* Frequently accessed data cached
* TTL-based caching
* Geo queries for driver location
* Used for:

  * Ride lookup
  * Driver availability
  * Location updates

---

# Ride Lifecycle

```
CREATED
   ↓
DRIVER_ASSIGNED
   ↓
COMPLETED / CANCELLED
```

---

# Security

* OAuth2 with Keycloak
* JWT-based authentication
* Role-based authorization
* Gateway-level security enforcement

---

# Observability Stack

## Metrics

* Prometheus scrapes `/actuator/prometheus`

## Logs

* Loki collects logs via Promtail

## Tracing

* Tempo collects traces (Zipkin format)

## Visualization

* Grafana dashboards

---

## Observability Flow

```
Metrics → Prometheus → Grafana
Logs    → Promtail → Loki → Grafana
Traces  → Tempo → Grafana
```

---

# API Documentation

* Swagger enabled for all services
* Aggregated at Gateway:

```
http://localhost:9000/swagger-ui
```

Includes:

* User APIs
* Driver APIs
* Ride APIs
* Location APIs
* AI APIs

---

# Resilience Features

* Circuit Breaker (Gateway)
* Fallback APIs
* Retry mechanisms
* Rate limiting

---

# Project Structure

```
ride-sharing-backend/
│
├── api-gateway/
├── user-service/
├── driver-service/
├── ride-service/
├── location-service/
├── rag-service/
├── shared-core/
│
├── observability/
│   ├── prometheus/
│   ├── loki/
│   ├── tempo/
│   └── grafana/
│
├── docker-compose.yml
```

---

# Running the Project

## 1️. Start Infrastructure

```bash
docker compose up -d
```

Includes:

* Kafka
* Redis
* PostgreSQL
* Prometheus
* Grafana
* Loki
* Tempo

---

## 2️. Start Services

Run each Spring Boot service:

```bash
mvn spring-boot:run
```

---

## 3️. Access Services

| Service    | URL                              |
| ---------- | -------------------------------- |
| Gateway    | http://localhost:9000            |
| Swagger    | http://localhost:9000/swagger-ui |
| Grafana    | http://localhost:3000            |
| Prometheus | http://localhost:9090            |

---

# Key Features

✔ Microservices architecture
✔ Event-driven system (Kafka)
✔ Geo-based driver matching
✔ Redis caching
✔ Circuit breaker & retry
✔ DLQ handling
✔ Observability (metrics, logs, traces)
✔ Swagger API portal
✔ AI-powered RAG service

---

# Future Improvements

* Kafka consumer lag monitoring
* Distributed locking for driver assignment
* Load testing (k6)
* Kubernetes deployment (HPA autoscaling)
* Alerting system (Grafana alerts)
* ETA calculation service

---

# Why This Project Stands Out

This project demonstrates:

* Real-world backend architecture
* Scalability & fault tolerance
* Observability-first design
* Event-driven microservices
* Production-level patterns

---

# Author

**Arijit Das**

---
