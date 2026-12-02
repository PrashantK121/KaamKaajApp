# KaamKaaj

> **Local kaam, local log.** A voice-first, dead-simple directory of local service providers for tier-3 Indian cities.

KaamKaaj connects **local service providers** (electricians, plumbers, house helpers, delivery helpers, carpenters, painters, tailors…) with **local consumers**. It is intentionally *much simpler* than Google Business or Justdial.

## What makes it different

| | |
|---|---|
| 🧩 **Microservices** | Spring Cloud Gateway in front of 7 Spring Boot services + a Python AI service, SNS/SQS events, one DB per service. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). |
| 🎙️ **Voice onboarding for providers** | A provider who cannot read or write can register just by talking. The app asks one question at a time, repeats the answer back, and moves on only when the provider says *"haan, theek hai"*. |
| 🔎 **Two ways to find help** | Consumers can **search / browse manually** (primary path) **or** just ask the voice assistant: *"Mujhe parcel bhejne ke liye koi chahiye"* → the best available providers, ranked by rating & feedback. |
| 📇 **Directory, not booking** | No bookings, no in-app payments between users. Consumers see contact details, rate card, rating and categories, then **call / WhatsApp** the provider directly and negotiate. |
| 🟢 **Fresh listings** | "Available now" toggle + business hours. Providers inactive for 15 days get flagged; 30 days → hidden. Consumers never call a dead number. |
| 💬 **WhatsApp-only login & messaging** | No SMS costs. Login is a "reverse OTP" via WhatsApp. |
| 💳 **Provider subscriptions** | Free for the first 3 months, then plans (Basic / Pro / Max Pro). **Always free for consumers.** |

## Repository layout

```
apps/mobile        React Native + Expo (TypeScript) — consumer & provider app
apps/admin         React + Vite (TypeScript) — support / verification panel
services/api-gateway          Spring Cloud Gateway — single entry point, routing + load balancing
services/auth-service         WhatsApp reverse-OTP login, users, JWT
services/provider-service     provider profiles, availability, rate card, verification
services/catalog-service      categories + category requests (support queue)
services/search-service       PostGIS search read model + ranking
services/review-service       contact events, ratings, reports
services/payment-service      provider subscriptions & Razorpay
services/notification-service WhatsApp + FCM messages
services/libs                 shared: common-web, common-events
services/ai-service           Python · FastAPI — voice & AI layer (Bedrock, Transcribe, Polly)
deploy/helm        Helm charts for Kubernetes (EKS)
config/            Per-environment runtime config (managed on the `config` branch)
infra/             Terraform — AWS infra + app deployment
docs/              PRD, architecture, ADRs, API contract
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full picture.

## Branches

| Branch | Holds | Feature branches |
|---|---|---|
| `main` | Production state | `hotfix/*` |
| `develop` | Application code (`apps/`, `services/`, `deploy/`) | `feature/*` |
| `infra` | Terraform (`infra/`) | `infra/*` |
| `config` | Runtime configuration (`config/`) — changes restart pods, **never rebuild images** | `config/*` |

Details: [docs/BRANCHING.md](docs/BRANCHING.md) · [docs/CONFIG_MANAGEMENT.md](docs/CONFIG_MANAGEMENT.md)

## Prerequisites

- Java 25 (LTS) + Maven 3.9+
- Node.js 20+ (LTS) + npm
- Python 3.12+
- Docker + Docker Compose
- Terraform 1.9+, Helm 3, kubectl, AWS CLI v2

## Quickstart (local)

```bash
# everything: gateway on http://localhost:8080 + all services + Postgres + Redis + LocalStack (SNS/SQS)
docker compose up --build

# build + test all Java microservices
cd services && mvn verify

# one service natively (needs Postgres; add --kaamkaaj.events.enabled=false to run without LocalStack)
cd services && mvn -pl catalog-service -am spring-boot:run

# ai-service alone
cd services/ai-service && pip install -e ".[dev]" && uvicorn app.main:app --reload --port 8000

# mobile app
cd apps/mobile && npm install && npx expo start

# admin panel
cd apps/admin && npm install && npm run dev
```

## Publishing to GitHub

```bash
git remote add origin git@github.com:<you>/kaamkaaj.git
git push -u origin main develop infra config
```

Then in GitHub settings: protect `main`, `infra`, `config`; create Environments `dev`, `staging`, `prod` (prod with required reviewers); add the AWS OIDC role ARN as a secret (see [infra/README.md](infra/README.md)).

## Docs

- [PRD (draft)](docs/PRD.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Voice assistant](docs/VOICE_ASSISTANT.md)
- [WhatsApp login](docs/WHATSAPP_LOGIN.md)
- [Subscriptions](docs/SUBSCRIPTIONS.md)
- [Compliance](docs/COMPLIANCE.md)
- [Roadmap](docs/ROADMAP.md)
- [ADRs](docs/adr/)
