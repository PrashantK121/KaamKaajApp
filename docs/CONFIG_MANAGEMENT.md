# Configuration management — change properties without rebuilding

**Requirement:** a property change must only need an application restart, never a new build/image.

## Design

```
config branch                 Terraform (modules/app-release)             EKS
config/prod/<service>.yml ►  helm_release values.config.content  ──►  ConfigMap → /etc/kaamkaaj/application.yml
                              image tag ◄── SSM /kaamkaaj/prod/<service>/image_tag (unchanged)
                              chart: checksum/config = sha256(content) on pod template
                                                   │ changed?
                                                   └──► rolling restart (same image tag)
```

### 1. Images ship defaults only
- `services/<service>/src/main/resources/application.yml` — safe defaults for a native local run.
- `services/ai-service/app/settings.py` — `Settings` defaults.

### 2. Environment values are mounted at runtime
- **Spring Boot**: `spring.config.import: optional:file:/etc/kaamkaaj/application.yml` — the file from the ConfigMap overrides defaults. Every tunable is bound through `@ConfigurationProperties` (see `KaamkaajProperties`).
- **Python**: `KAAMKAAJ_CONFIG_FILE=/etc/kaamkaaj/config.yml` is loaded by `Settings`; env vars override the file.
- Precedence: env vars (secrets) > mounted file > built-in defaults.

### 3. Secrets never live in git
AWS Secrets Manager → **External Secrets Operator** (`ExternalSecret` in the Helm chart) → K8s Secret → `envFrom`. Rotating a secret = update in Secrets Manager + restart.

### 4. Restart is automatic
The Helm Deployment template has:
```yaml
annotations:
  checksum/config: {{ .Values.configChecksum }}
```
The chart computes it with `{{ .Values.config.content | sha256sum }}` (template: `deploy/helm/kaamkaaj-service/templates/deployment.yaml`). Changing the file changes the annotation → Kubernetes performs a rolling restart with the **same image**. Zero downtime with ≥2 replicas.

The image tag is **not** a Terraform input: `modules/app-release` reads it from SSM Parameter Store (`/kaamkaaj/<env>/<service>/image_tag`). Only `app-deploy.yml` writes that parameter, so a config deploy can never change or rebuild the image.

### 5. The `config` branch
- Holds `config/{local,dev,staging,prod}/<service>.yml`, one file per microservice (`api-gateway`, `auth-service`, …, `ai-service`). `local` is for docker compose only and is never deployed.
- Workflow `.github/workflows/config-deploy.yml` triggers **only** on `config` branch + `config/**` paths. It checks out the deployed infra code (`infra` branch for dev/staging, `main` for prod) plus `config/` from the `config` branch, and runs `terraform apply -target=module.service` (every microservice release) with `-var config_dir=...`. No build step exists in that workflow.
- `prod` changes require GitHub Environment approval.

### 6. Local equivalent
`docker compose` mounts `./config/local/<service>.yml`. Edit → `docker compose restart <service>` → new value active, no rebuild.

**Gateway routes are config too.** Adding, removing or re-pointing a route in `config/<env>/api-gateway.yml` takes effect on restart. This was checked by running the same gateway jar with an edited route file: the removed route returned 404, the others were still routed.

## Adding a new property (checklist)
1. Add field + default to `KaamkaajProperties` (Java) or `Settings` (Python) — feature branch.
2. Document it in this file's table below.
3. Set per-env values in `config/<env>/...yml` via a `config/*` PR.

## Property catalogue (initial)
| Service | Key | Default | Meaning |
|---|---|---|---|
| api-gateway | `spring.cloud.gateway.server.webmvc.routes` | see yml | Route table (path → `lb://<service>`) |
| all | `kaamkaaj.security.jwt-enabled` | false | Validate JWTs (turn on once auth issues tokens) |
| services with events | `kaamkaaj.events.topic` / `.queue` / `.enabled` | per env | SNS topic / SQS queue names |
| provider-service | `kaamkaaj.provider.freshness.inactive-badge-days` | 15 | Days without activity → "not recently active" |
| provider-service | `kaamkaaj.provider.freshness.hide-after-days` | 30 | Days without activity → hidden |
| provider-service | `kaamkaaj.provider.availability.auto-expire` | `END_OF_DAY` | When "available now" turns off (`END_OF_DAY` / `HOURS`) |
| review-service | `kaamkaaj.review.cooldown-days` | 30 | One rating per consumer–provider pair per window |
| review-service | `kaamkaaj.review.min-minutes-after-contact` | 0 (10 in env config) | Rating allowed only this long after a Call/WhatsApp tap |
| payment-service | `kaamkaaj.payment.trial-days` | 90 | Free trial length |
| payment-service | `kaamkaaj.payment.grace-days` | 7 | PAST_DUE grace before falling back to FREE |
| search-service | `kaamkaaj.search.weights.*` | see yml | Ranking weights |
| auth-service | `kaamkaaj.auth.challenge-ttl-seconds` | 300 | Reverse-OTP challenge validity |
| notification-service | `kaamkaaj.notification.quiet-start` / `quiet-end` | 21:00 / 08:00 | No non-urgent nudges at night (IST) |

## Future option
Spring Cloud Kubernetes config watcher can hot-reload `@RefreshScope` beans without restart. Not enabled initially — restart-on-change is simpler and safer.
