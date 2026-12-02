# KaamKaaj backend services

Java microservices (Maven multi-module, Spring Boot 4.2 · Java 25 · Spring Cloud 2026.0 · Spring Cloud AWS) plus the Python `ai-service`.

| Module | Local port | DB | Publishes | Consumes |
|---|---|---|---|---|
| `api-gateway` | 8080 | — | — | — |
| `auth-service` | 8081 | `auth` (+ Redis) | `auth-events` | — |
| `provider-service` | 8082 | `provider` | `provider-events` | provider-service queue |
| `catalog-service` | 8083 | `catalog` | `catalog-events` | — |
| `search-service` | 8084 | `search` (PostGIS) | — | search-service queue |
| `review-service` | 8085 | `review` | `review-events` | — |
| `payment-service` | 8086 | `payment` | `payment-events` | payment-service queue |
| `notification-service` | 8087 | — | — | notification-service queue |
| `ai-service` (Python) | 8000 | — | — | — |
| `libs/common-web` | | | | security (JWT resource server), correlation id |
| `libs/common-events` | | | | event contracts (`Events.java`), `EventPublisher` |

In containers and on EKS, every Java service listens on 8080 (set in `config/<env>/<service>.yml`).

```bash
mvn verify                                    # build + test everything
mvn -pl search-service -am verify             # one service (+ the libs it needs)
mvn -pl catalog-service -am spring-boot:run   # run natively (Postgres needed; LocalStack or --kaamkaaj.events.enabled=false)
docker build --build-arg SERVICE=provider-service -t kaamkaaj/provider-service .   # image (shared Dockerfile)
```

Architecture, events and rules: [docs/ARCHITECTURE.md](../docs/ARCHITECTURE.md) · [CLAUDE.md](../CLAUDE.md).
