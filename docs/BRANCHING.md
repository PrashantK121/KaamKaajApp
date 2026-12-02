# Branching strategy

One repository, one directory layout on every branch. Branches are **lanes** of change, each with its own CI/CD workflow.

```
main  ◄── PR ── develop ◄── feature/*      (app code: apps/, services/, deploy/)
  ▲  ◄── PR ── infra   ◄── infra/*         (Terraform: infra/)
  ▲  ◄── PR ── config  ◄── config/*        (runtime config: config/)
  └── hotfix/*
```

| Branch | Allowed paths | On push | Deploys to |
|---|---|---|---|
| `feature/*` | `apps/**`, `services/**`, `deploy/**`, `docs/**` | CI (test/lint) | — |
| `develop` | same | CI + build images → ECR | `dev` (via `app-deploy.yml`) |
| `infra/*` | `infra/**` | `terraform fmt/validate/plan` | — |
| `infra` | `infra/**` | plan + apply | `dev` → `staging` (approval) |
| `config/*` | `config/**` | YAML lint + schema check | — |
| `config` | `config/**` | apply ConfigMaps + rolling restart | `dev`, `staging`, `prod` (prod needs approval) |
| `main` | all (via PRs only) | — | `prod` (app + infra, approval required) |

## Rules
1. Never commit directly to `main`, `develop`, `infra`, `config` — PRs only, ≥1 review.
2. Keep a PR inside one lane. A feature needing a new config key: add the key **with a default** in code (feature branch), then set env-specific values in a separate `config/*` PR.
3. `main` is periodically synced back into `develop`, `infra` and `config` after releases/hotfixes.
4. Workflow triggers use both **branch** and **path** filters, so a config-only change can never trigger an image build.
5. Commit style: Conventional Commits (`feat(provider-service):`, `fix(mobile):`, `infra:`, `config(prod):`).
