# Job Application Portal — Microservices Architecture

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                         CLIENT                              │
│                    (Postman / Browser)                      │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                     API GATEWAY                             │
│                       (8084)                                │
│         /company/**  /jobs/**  /reviews/**                  │
└──────────┬──────────────┬─────────────────┬────────────────┘
           │              │                 │
           ▼              ▼                 ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│   CompanyMS   │ │     JobMS     │ │   ReviewMS    │
│    (8081)     │ │    (8082)     │ │    (8083)     │
│               │ │               │ │               │
│ CRUD Company  │ │  CRUD Jobs    │ │ CRUD Reviews  │
│ Consumes avg  │ │  Calls        │ │ Publishes     │
│ rating from   │ │  CompanyMS    │ │ rating msg    │
│ RabbitMQ      │ │  ReviewMS     │ │ to RabbitMQ   │
│               │ │  via Feign    │ │               │
└───────┬───────┘ └───────┬───────┘ └───────┬───────┘
        │                 │                 │
        ▼                 ▼                 ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│   CompanyDB   │ │     JobDB     │ │   ReviewDB    │
│  (PostgreSQL) │ │  (PostgreSQL) │ │  (PostgreSQL) │
└───────────────┘ └───────────────┘ └───────────────┘
        │                                   │
        └──────────────┬────────────────────┘
                       │
                       ▼
            ┌─────────────────────┐
            │      RabbitMQ       │
            │  companyRatingQueue │
            │  (async avg rating) │
            └─────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                  SUPPORTING SERVICES                        │
│                                                             │
│  ┌─────────────────┐        ┌─────────────────┐            │
│  │Service Registry │        │  Config Server  │            │
│  │    (8761)       │        │    (8080)       │            │
│  │  Eureka Server  │        │  Git-backed     │            │
│  │  All services   │        │  Central config │            │
│  │  register here  │        │  for all        │            │
│  └─────────────────┘        │  services       │            │
│                             └─────────────────┘            │
│  ┌─────────────────┐        ┌─────────────────┐            │
│  │     Zipkin      │        │    pgAdmin      │            │
│  │    (9411)       │        │    (5050)       │            │
│  │  Distributed    │        │  PostgreSQL UI  │            │
│  │  Tracing        │        │                 │            │
│  └─────────────────┘        └─────────────────┘            │
└─────────────────────────────────────────────────────────────┘
```

## Flow

```
Request Flow (Synchronous):
────────────────────────────
Client → Gateway → JobMS → CompanyMS (Feign)
                         → ReviewMS  (Feign)
                         → returns JobWithCompanyDTO

Async Rating Flow:
───────────────────
Client → Gateway → ReviewMS
                   ↓ saves review
                   ↓ publishes to RabbitMQ
                   ↓ returns immediately ✅

                   CompanyMS (in background)
                   ↓ consumes message
                   ↓ calculates avg rating
                   ↓ updates company ✅

Service Registration:
──────────────────────
All services → register → Eureka (8761)
All services → fetch config → Config Server (8080)
All services → send traces → Zipkin (9411)
```


## Services

| Service | Port | Description |
|---------|------|-------------|
| Service Registry | 8761 | Eureka server — all services register here |
| Config Server | 8080 | Centralized Git-backed configuration |
| CompanyMS | 8081 | Manages companies, consumes RabbitMQ messages to update average rating |
| JobMS | 8082 | Manages jobs, aggregates company + review data via OpenFeign |
| ReviewMS | 8083 | Manages reviews, publishes rating messages to RabbitMQ |
| API Gateway | 8084 | Single entry point, routes to all services |

## Tech Stack

- **Java 17**, **Spring Boot 3.x**, **Maven**
- **Spring Cloud** — Eureka, Gateway, Config, OpenFeign, LoadBalancer
- **PostgreSQL** — database per service pattern
- **RabbitMQ** — async messaging for average rating computation
- **Resilience4j** — Circuit Breaker, Retry, Rate Limiter
- **Zipkin + Micrometer** — distributed tracing
- **Docker + Docker Compose** — containerization

## Infrastructure

Started via `docker-compose.yml`:

| Container | Port | Purpose |
|-----------|------|---------|
| postgres_container | 5432 | Shared PostgreSQL server |
| pgadmin_container | 5050 | Database UI |
| zipkin | 9411 | Distributed tracing UI |
| rabbitmq | 5672 / 15672 | Message broker / Management UI |

## Database Design

Each service has its own database — **database-per-service** pattern:

| Service | Database |
|---------|----------|
| CompanyMS | CompanyMS |
| JobMS | JobMS |
| ReviewMS | ReviewMS |

No JPA joins across services. Services reference each other via plain `companyId` field, with data aggregated at the API layer via OpenFeign.

## Inter-Service Communication

**Synchronous (OpenFeign):**
JobMS ──────────────────────→ CompanyMS
──────────────────────→ ReviewMS
returns JobWithCompanyDTO combining
Job + Company + Reviews

**Asynchronous (RabbitMQ):**
ReviewMS ──publishes──→ companyRatingQueue ──consumes──→ CompanyMS
calculates avg rating
updates company ✅

## API Endpoints (via Gateway)

### Companies
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/company` | Get all companies |
| GET | `/company/{id}` | Get company by ID |
| POST | `/company` | Create company |
| PUT | `/company/{id}` | Update company |
| DELETE | `/company/{id}` | Delete company |

### Jobs
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/jobs` | Get all jobs with company + reviews |
| GET | `/jobs/{id}` | Get job by ID |
| POST | `/jobs` | Create job |
| PUT | `/jobs/{id}` | Update job |
| DELETE | `/jobs/{id}` | Delete job |

### Reviews
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/reviews?companyId={id}` | Get all reviews for a company |
| GET | `/reviews/{reviewId}` | Get review by ID |
| POST | `/reviews?companyId={id}` | Add review (triggers avg rating update) |
| PUT | `/reviews/{reviewId}` | Update review |
| DELETE | `/reviews/{reviewId}` | Delete review |

## Configuration Profiles

Each service has two property files:

| File | Used When |
|------|-----------|
| `application.properties` | Local development (`localhost`) |
| `application-docker.properties` | Docker (`container names`) |

Key difference:
```properties
# application.properties (local)
spring.datasource.url=jdbc:postgresql://localhost:5432/CompanyMS
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
spring.rabbitmq.host=localhost

# application-docker.properties (Docker)
spring.datasource.url=jdbc:postgresql://postgres:5432/CompanyMS
eureka.client.service-url.defaultZone=http://service-register:8761/eureka/
spring.rabbitmq.host=rabbitmq
```

## Running Locally

### Prerequisites
- Java 17
- Maven
- Docker Desktop

### 1. Start infrastructure
```bash
docker-compose up -d
```

### 2. Create databases in pgAdmin (`http://localhost:5050`)
```sql
CREATE DATABASE "CompanyMS";
CREATE DATABASE "JobMS";
CREATE DATABASE "ReviewMS";
```

### 3. Start services in order

ServiceRegistry  → http://localhost:8761
ConfigServer     → http://localhost:8080
CompanyMS        → http://localhost:8081
JobMS            → http://localhost:8082
ReviewMS         → http://localhost:8083
Gateway          → http://localhost:8084


### 4. Verify
Eureka Dashboard    → http://localhost:8761
RabbitMQ Management → http://localhost:15672  (guest/guest)
Zipkin UI           → http://localhost:9411

### 5. Test via Gateway
GET  http://localhost:8084/jobs
GET  http://localhost:8084/company
POST http://localhost:8084/reviews?companyId=1

## Running with Docker

### 1. Build JARs
```bash
# Run in each service folder
./mvnw clean package -DskipTests
```

### 2. Build Docker images
```bash
docker build -t serviceregistry:latest .
docker build -t configserver:latest .
docker build -t companyms:latest .
docker build -t jobms:latest .
docker build -t reviewms:latest .
docker build -t gateway:latest .
```

### 3. Run all services
```bash
docker-compose up -d
```

## Fault Tolerance (Resilience4j)

Applied on CompanyMS calls from JobMS:

| Feature | Config |
|---------|--------|
| Circuit Breaker | Opens after 50% failure rate (min 5 calls, window 10) |
| Retry | Max 5 attempts, 2s wait between retries |
| Rate Limiter | 2 requests per 4 seconds |

## Distributed Tracing

All services send traces to Zipkin:
```properties
management.tracing.sampling.probability=1.0
management.zipkin.tracing.endpoint=http://zipkin:9411/api/v2/spans
```

View complete request journeys across all services at `http://localhost:9411`.

## Notes

- `TimeZone.setDefault(TimeZone.getTimeZone("UTC"))` added in every service's main class and test class to fix `Asia/Calcutta` vs `Asia/Kolkata` timezone mismatch between Windows JVM and PostgreSQL Docker container
- `spring.jpa.hibernate.ddl-auto=create-drop` used in development — tables recreated on each restart
- `SPRING_PROFILES_ACTIVE=docker` set in each Dockerfile to activate Docker-specific properties

## Future Work

- Migrate to **Kubernetes** (replacing Eureka with K8s-native service discovery via kube-dns)
- Add Spring Security + JWT authentication
- Expand unit and integration test coverage
