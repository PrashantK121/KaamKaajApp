# Architecture: microservices

## Overview

```mermaid
flowchart LR
  subgraph Clients
    M[Mobile app<br/>Expo / React Native]
    A[Admin panel<br/>React + Vite]
  end

  ALB[AWS ALB<br/>edge load balancer · TLS]

  subgraph EKS["EKS · namespace kaamkaaj"]
    GW[api-gateway<br/>Spring Cloud Gateway<br/>JWT · routing · lb://]
    AUTH[auth-service]
    PROV[provider-service]
    CAT[catalog-service]
    SRCH[search-service]
    REV[review-service]
    PAY[payment-service]
    NOTI[notification-service]
    AI[ai-service<br/>FastAPI]
  end

  subgraph Data["AWS managed"]
    RDS[(RDS PostgreSQL<br/>one DB per service)]
    REDIS[(ElastiCache Redis)]
    SNS{{SNS topics}}
    SQS[[SQS queues + DLQs]]
    S3[(S3 media)]
    BR[Bedrock · Transcribe · Polly]
  end

  WA[WhatsApp Cloud API]
  RZ[Razorpay]
  FCM[FCM push]

  M --> ALB
  A --> ALB
  ALB --> GW
  GW --> AUTH & PROV & CAT & SRCH & REV & PAY & AI
  PROV -. lb:// sync .-> CAT
  AI -. via gateway .-> GW
  AUTH & PROV & CAT & REV & PAY -- publish --> SNS
  SNS --> SQS
  SQS -- consume --> SRCH & PAY & PROV & NOTI
  AUTH & PROV & CAT & SRCH & REV & PAY --> RDS
  AUTH --> REDIS
  AI --> BR
  PROV & AI --> S3
  WA -- webhook --> GW
  RZ -- webhook --> GW
  NOTI --> WA & FCM
  PAY --> RZ
```

## Load balancing happens at two layers
1. **Edge: AWS ALB.** Created from the api-gateway Ingress by the AWS Load Balancer Controller. It sends traffic only to api-gateway pods and terminates TLS.
2. **Inside the cluster: Spring Cloud LoadBalancer.** The gateway routes to `lb://<service>`.
   - On EKS, **Spring Cloud Kubernetes** discovers each service's pods (needs the `rbac.discovery` Helm value), and the load balancer spreads calls across them (`mode: POD`).
   - Locally, `spring.cloud.discovery.client.simple.instances` points the same `lb://` names at docker-compose hosts.
   - Service-to-service HTTP calls (for example provider-service → catalog-service) use the same mechanism: a `@LoadBalanced RestClient` with an HTTP interface client.

There is no Eureka. Kubernetes is the service registry.

## Services
| Service | Owns (its own DB) | Public routes (through the gateway) | Publishes → / ← consumes |
|---|---|---|---|
| **api-gateway** | — (routing, JWT check, CORS, rate limit TODO) | everything | — |
| **auth-service** | `auth`: users, consents, device tokens; Redis: login challenges | `/v1/auth/**`, `/v1/webhooks/whatsapp`, `/.well-known/jwks.json` | → `user.registered` |
| **provider-service** | `provider`: profile, hours, rate card, availability, verification | `/v1/providers/**`, `/v1/admin/providers/**` | → `provider.updated`, `provider.verified` · ← `subscription.changed`, `category.request.resolved`, `rating.updated` |
| **catalog-service** | `catalog`: categories, category requests | `/v1/categories/**`, `/v1/category-requests/**`, `/v1/admin/category-requests/**` | → `category.request.resolved` |
| **search-service** | `search`: PostGIS read model `provider_index` | `/v1/search/**` | ← `provider.*`, `rating.updated`, `subscription.changed` |
| **review-service** | `review`: contact events, ratings, reports | `/v1/providers/*/contact-events`, `/v1/providers/*/ratings/**`, `/v1/reports/**` | → `rating.updated`, `report.created` |
| **payment-service** | `payment`: plans, subscriptions, payments, webhook log | `/v1/plans/**`, `/v1/subscriptions/**`, `/v1/webhooks/razorpay` | → `subscription.changed` · ← `provider.verified` (starts the trial) |
| **notification-service** | — (stateless) | none (internal) | ← every event that should reach a user |
| **ai-service** (Python) | — (stateless) | `/ai/**` | calls the other services through the gateway |

Rules:
- A service reads and writes **only its own database**. Other services' data is reached through their API or their events.
- Event contracts live only in `services/libs/common-events` (`Events.java`).
- Each service validates JWTs itself (`libs/common-web`), so the gateway isn't the only check.

## Events (SNS → SQS)
| Topic (`kaamkaaj-<env>-…`) | Event types | Subscribed queues |
|---|---|---|
| `auth-events` | `user.registered` | notification |
| `provider-events` | `provider.updated`, `provider.verified` | search, payment, notification |
| `catalog-events` | `category.request.resolved` | provider, notification |
| `review-events` | `rating.updated`, `report.created` | search, provider, notification |
| `payment-events` | `subscription.changed` | provider, search, notification |

- Delivery is raw. Each message carries an `eventType` attribute, and every queue has a dead-letter queue after 5 failed receives.
- Consumers must be **idempotent**: deduplicate by `eventId`.
- TODO: a transactional outbox in producers.
- The definitions live in `infra/modules/messaging` plus `infra/stack/main.tf` (`local.subscriptions`) for AWS, and `deploy/local/localstack-init.sh` for local runs.

## Provider voice onboarding: sequence
```mermaid
sequenceDiagram
  participant P as Provider app
  participant GW as api-gateway
  participant AI as ai-service
  participant B as Bedrock/Transcribe/Polly
  participant CAT as catalog-service
  participant PROV as provider-service
  participant Q as SNS/SQS
  participant PAY as payment-service

  P->>GW: POST /ai/v1/onboarding/sessions
  GW->>AI: lb://ai-service
  loop each question (confirm / repeat)
    P->>GW: answer audio
    GW->>AI: forward
    AI->>B: transcribe, extract slot, speak confirmation
    AI-->>P: "Aapne kaha: Plumber. Sahi hai?"
  end
  AI->>GW: GET /v1/categories (match spoken category)
  GW->>CAT: lb://catalog-service
  AI->>GW: POST /v1/providers
  GW->>PROV: lb://provider-service
  PROV->>Q: provider.updated
  Note over PROV,Q: after admin verification
  PROV->>Q: provider.verified
  Q->>PAY: start 3-month free trial
  PAY->>Q: subscription.changed
```

## Search ranking
`score = w1·availableNow + w2·bayesianRating + w3·(1 − distance/radius) + w4·recency + w5·planBoost`
- Implemented in `search-service` `RankingScorer`.
- Weights are config (`kaamkaaj.search.weights.*`), so tuning them needs a restart, not a rebuild.

## Deployment
- Every service is a Docker image. Java services share `services/Dockerfile` (`--build-arg SERVICE=<name>`).
- **Terraform** deploys one Helm release per service with a `for_each` over `local.services` in `infra/stack/main.tf`.
- Each service gets its own IAM role (IRSA) that can publish only to its own topic and read only its own queue.
- There's one RDS instance with a database and user per service. Credentials go into Secrets Manager (`kaamkaaj/<env>/<service>/db`), and `modules/db-init` creates the databases.
- Config changes on the `config` branch restart pods and never rebuild images. See `CONFIG_MANAGEMENT.md`.
