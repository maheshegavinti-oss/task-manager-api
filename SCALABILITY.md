# 📈 Scalability & Architecture Notes

## Current Architecture (Monolith)

The current implementation is a well-structured monolith — intentionally simple for the scope of this assignment, but designed so each layer can evolve independently.

---

## Scaling Strategies

### 1. Horizontal Scaling (Stateless Design)
Because JWT is stateless (no server-side sessions), **multiple instances** of the API can run behind a load balancer (e.g. AWS ALB, NGINX) with zero session-sharing overhead. Just deploy N containers and distribute traffic.

```
           ┌─────────────┐
Clients ──▶│  Load Balancer│
           └──────┬──────┘
          ┌───────┴────────┐
     API Instance 1   API Instance 2
          └───────┬────────┘
                  │
            MySQL (RDS / Primary)
```

### 2. Caching with Redis
Expensive or repeated reads (e.g. user lookups on every JWT validation, task list queries) can be cached:

```java
// Example: cache user by email to avoid DB hit per request
@Cacheable(value = "users", key = "#email")
public User findByEmail(String email) { ... }
```

- Spring Cache + Redis (`spring-boot-starter-data-redis`)
- Cache TTL: 5–15 min for user data, shorter for task lists
- Cache invalidation on update/delete

### 3. Database Scaling
- **Read replicas**: Route `SELECT` queries to replicas via Spring's `AbstractRoutingDataSource`
- **Connection pooling**: HikariCP (default in Spring Boot) handles burst traffic efficiently
- **Pagination**: Already implemented — prevents full-table scans on large datasets
- **Indexes**: Add indexes on `tasks.user_id`, `tasks.status`, `tasks.created_at` for fast filtering

### 4. Microservices Decomposition (Future)
When traffic demands it, the monolith splits naturally along these service boundaries:

| Service           | Responsibility                        |
|-------------------|---------------------------------------|
| `auth-service`    | Registration, login, JWT issuing      |
| `task-service`    | CRUD for tasks, filtering, pagination |
| `user-service`    | User profile management               |
| `admin-service`   | Cross-user queries, audit logs        |

Inter-service communication: REST (sync) or Kafka/RabbitMQ (async events).

### 5. Async Processing & Event-Driven
For non-blocking operations (e.g. email notifications on task due dates):

```java
@Async
public void sendDueDateReminder(Task task) { ... }
```

Or publish domain events to Kafka:
```
TaskCreatedEvent → notification-service → sends email/push
```

### 6. Docker & Container Orchestration
```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY target/task-manager-api.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Deploy with:
- **Docker Compose** (dev/staging): API + MySQL + Redis in one `docker-compose.yml`
- **Kubernetes** (production): HPA (Horizontal Pod Autoscaler) scales pods on CPU/RPS metrics

### 7. API Gateway
In a microservices setup, an API Gateway (Spring Cloud Gateway / Kong) handles:
- Centralized JWT validation
- Rate limiting per user/IP
- Request routing to downstream services
- SSL termination

---

## Observability
- **Logging**: SLF4J + Logback → structured JSON logs → ELK stack or CloudWatch
- **Metrics**: Spring Actuator + Micrometer → Prometheus → Grafana dashboards
- **Tracing**: OpenTelemetry → Jaeger/Zipkin for distributed request tracing

---

## Summary

| Concern         | Current Solution       | Scale-Up Path               |
|-----------------|------------------------|-----------------------------|
| Auth            | JWT (stateless)        | Token rotation, refresh tokens |
| Session         | Stateless              | Already horizontally scalable |
| DB reads        | JPA + pagination       | Redis cache + read replicas |
| DB writes       | Single MySQL           | Sharding / Aurora           |
| Deployment      | JAR / single server    | Docker + Kubernetes + HPA   |
| Service coupling| Monolith               | Microservices + Kafka        |
