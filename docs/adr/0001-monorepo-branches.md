# ADR-0001: Monorepo with lane branches (develop / infra / config)

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
We need separate flows for application code, infrastructure and runtime configuration, but separate repos add overhead for a small team.

## Decision
Single repository, same layout on all branches. Branches act as lanes: `develop` (app code), `infra` (Terraform), `config` (runtime config), `main` (production). GitHub Actions use branch + path filters.

## Consequences
Simple merges and shared docs/contracts. Discipline needed to keep PRs inside one lane (enforced by CODEOWNERS and workflow path filters).
