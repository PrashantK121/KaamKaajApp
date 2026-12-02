# ADR-0005: Externalised config — property changes restart, never rebuild

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
Changing a threshold or feature flag must not require a new build/image.

## Decision
Images ship defaults only. Per-env config lives in `config/<env>/*.yml` on the `config` branch, rendered to ConfigMaps mounted at `/etc/kaamkaaj/`. A `checksum/config` annotation triggers a rolling restart on change. Secrets via Secrets Manager + External Secrets Operator. See docs/CONFIG_MANAGEMENT.md.

## Consequences
Config deploys take ~1 minute and are independently auditable/approvable. All tunables must be properties with defaults.
