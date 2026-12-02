# CLAUDE.md — working in the KaamKaaj repo

KaamKaaj is a voice-first **directory** (not a booking app) of local service providers for tier-3 Indian cities. Read `README.md` and `docs/PRD.md` first for product context.

## Product rules that must never be violated
- **No booking, no consumer payments.** Consumers see contact details and call/WhatsApp providers directly. Payments exist only for **provider subscriptions**.
- **Consumers are always free.** Providers get a 3-month free trial, then paid plans.
- **Manual search is the primary path; voice is an optional assist.** Every voice flow must have a manual equivalent.
- **WhatsApp-only messaging** (reverse-OTP login, notifications) + FCM push. Never add SMS providers.
- Never store raw Aadhaar numbers. Voice recordings need explicit consent (see `docs/COMPLIANCE.md`).
- UI must work for low-literacy users: large touch targets, icons + audio prompts, Hindi first, low bandwidth.

## Stack & commands
| Path | Stack | Build / test |
|---|---|---|
| `services/core-api` | Spring Boot 4.2, Java 25, Maven, PostgreSQL+PostGIS, Flyway | `mvn verify` · run: `mvn spring-boot:run` |
| `services/ai-service` | Python 3.12, FastAPI, boto3 (Bedrock/Transcribe/Polly) | `pip install -e ".[dev]"` · `pytest` · `ruff check .` |
| `apps/mobile` | Expo (React Native, TypeScript) | `npm install` · `npm run typecheck` · `npx expo start` |
| `apps/admin` | React + Vite (TypeScript) | `npm install` · `npm run build` · `npm run dev` |
| `deploy/helm` | Helm 3 charts | `helm lint deploy/helm/*` |
| `infra` | Terraform (AWS, EKS) | `terraform fmt -recursive` · `terraform validate` (in `infra/envs/<env>`) |

Local stack: `docker compose up --build` (mounts `config/dev/` into containers).

## Configuration — never require a rebuild for a property change
- Images contain only safe **defaults** (`application.yml`, `app/settings.py`).
- Environment values live in `config/<env>/<service>.yml` (on the `config` branch) → rendered as a K8s ConfigMap → mounted at `/etc/kaamkaaj/`.
- Spring imports it via `spring.config.import=optional:file:/etc/kaamkaaj/application.yml`; Python via `KAAMKAAJ_CONFIG_FILE`.
- Secrets: AWS Secrets Manager → External Secrets Operator → K8s Secret → env vars. **Never commit secrets.**
- Any new tunable (thresholds, feature flags, plan limits) must be a property with a default, bound via `@ConfigurationProperties` (Java) or `Settings` (Python) — not a hard-coded constant.
- Details: `docs/CONFIG_MANAGEMENT.md`.

## Branches
- `develop` ← `feature/*` (app code). `infra` ← `infra/*` (Terraform). `config` ← `config/*` (runtime config). `main` = production.
- Keep changes in the right lane: don't edit `infra/` on a feature branch or `config/` on an app branch.
- Conventional commits: `feat(core-api): ...`, `fix(mobile): ...`, `infra: ...`, `config(prod): ...`.

## Code conventions
- **core-api**: package-by-feature under `com.kaamkaaj.core.<module>` (`auth, provider, consumer, catalog, search, rating, contact, subscription, notification, admin, common`). Controllers thin, logic in services, DTOs as Java records. Schema changes only via new Flyway migrations (`V<n>__desc.sql`), never edit applied ones.
- **ai-service**: stateless; it never talks to the DB directly — it calls core-api. Prompts live in `app/prompts/` as files, not inline strings.
- **mobile**: all user-facing strings go through i18n (`src/i18n/hi.json`, `en.json`). Hindi is the default locale.
- API contract source of truth: `docs/api/openapi.yaml` — update it alongside any endpoint change.
- Record significant decisions as a new ADR in `docs/adr/`.
