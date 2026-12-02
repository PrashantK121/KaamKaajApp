# Architecture

## Overview

```mermaid
flowchart LR
  subgraph Clients
    M[Mobile app<br/>Expo / React Native]
    A[Admin panel<br/>React + Vite]
  end

  subgraph AWS ap-south-1
    ALB[ALB Ingress<br/>AWS Load Balancer Controller]
    subgraph EKS
      CORE[core-api<br/>Spring Boot 4 / Java 25]
      AI[ai-service<br/>FastAPI / Python]
      ADM[admin static<br/>nginx]
      CM[(ConfigMaps)]
      SEC[(K8s Secrets<br/>via External Secrets)]
    end
    RDS[(RDS PostgreSQL<br/>+ PostGIS)]
    REDIS[(ElastiCache Redis)]
    S3[(S3 media<br/>photos, voice clips)]
    SM[Secrets Manager]
    BR[Bedrock - Claude]
    TR[Transcribe]
    PO[Polly]
  end

  WA[WhatsApp Cloud API]
  RZ[Razorpay]
  FCM[Firebase Cloud Messaging]

  M --> ALB
  A --> ALB
  ALB --> CORE
  ALB --> AI
  ALB --> ADM
  AI --> CORE
  AI --> BR
  AI --> TR
  AI --> PO
  CORE --> RDS
  CORE --> REDIS
  CORE --> S3
  CORE --> WA
  WA -- webhook --> CORE
  CORE --> RZ
  RZ -- webhook --> CORE
  CORE --> FCM
  CM -.mounted.-> CORE
  CM -.mounted.-> AI
  SM --> SEC
  SEC -.env.-> CORE
  SEC -.env.-> AI
```

## Components

| Component | Responsibility |
|---|---|
| **core-api** | Source of truth. Auth (WhatsApp reverse OTP, JWT), providers, consumers, catalog & category requests, geo search, ratings, contact events, subscriptions, notifications, admin APIs. |
| **ai-service** | Stateless voice/AI layer. Speech-to-text (Transcribe), intent & slot extraction and dialogue (Bedrock/Claude), text-to-speech (Polly). Drives the onboarding state machine and the consumer assistant; persists results only via core-api. |
| **mobile** | One app, two modes (consumer / provider). Manual UI for everything; mic button for voice flows. |
| **admin** | Internal panel: verification, category request queue, moderation, subscriptions. |

## Provider voice onboarding — sequence

```mermaid
sequenceDiagram
  participant P as Provider (mobile)
  participant AI as ai-service
  participant T as Transcribe
  participant B as Bedrock
  participant PL as Polly
  participant C as core-api

  P->>AI: POST /v1/onboarding/sessions (lang=hi)
  AI->>PL: synthesize(question 1)
  AI-->>P: sessionId + audio(question 1)
  loop each question
    P->>AI: POST /sessions/{id}/answer (audio)
    AI->>T: transcribe(audio, hi-IN)
    AI->>B: extract slot (e.g. category) from transcript
    AI->>PL: synthesize("Aapne kaha: Electrician. Sahi hai?")
    AI-->>P: confirmation audio + parsed value
    P->>AI: POST /sessions/{id}/answer (audio "haan")
    AI->>B: classify yes/no
    alt confirmed
      AI-->>P: next question audio
    else rejected
      AI-->>P: repeat same question
    end
  end
  AI->>C: POST /v1/providers (draft profile)
  C-->>AI: providerId (+ categoryRequest if unknown category)
  AI-->>P: final summary + "Registration ho gaya"
```

## Search ranking (initial)
`score = w1·availableNow + w2·bayesianRating + w3·(1 − distance/radius) + w4·recency + w5·planBoost`
Weights are configuration properties (`kaamkaaj.search.weights.*`), tunable without rebuild.

## Data model (initial)
`app_user`, `provider`, `provider_category`, `business_hours`, `rate_card_item`, `category`, `category_request`, `contact_event`, `rating`, `report`, `plan`, `subscription`, `login_challenge` (Redis), `device_token`. See `services/core-api/src/main/resources/db/migration/V1__init.sql`.

## Deployment
- CI (GitHub Actions) builds & tests; on `develop`/`main` pushes images to ECR tagged with the git SHA.
- CD is Terraform: `infra/envs/<env>` applies AWS infra and the app workloads (Helm releases via the `helm` provider) with `image_tag` as input.
- Config changes on the `config` branch apply only the ConfigMap + trigger rolling restart — **no image build**. See `CONFIG_MANAGEMENT.md`.
