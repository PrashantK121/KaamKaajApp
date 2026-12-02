# ADR-0011: Database per service on one shared RDS instance

- **Status:** Accepted
- **Date:** 2026-12-03

## Context
Microservices must not share tables, but a separate RDS instance per service is too expensive at launch.

## Decision
One RDS PostgreSQL instance with a separate database and login per service (`auth, provider, catalog, search, review, payment`). Credentials are random, kept in Secrets Manager `kaamkaaj/<env>/<service>/db`, and synced only to that service. A Terraform-managed Kubernetes Job (`modules/db-init`) creates the databases and extensions. Flyway migrations live inside each service. Locally, `deploy/local/postgres-init.sql` sets up the same layout.

## Consequences
No cross-service joins and no FKs between services: references are plain UUIDs. A busy service can move to its own instance later by changing only its `DB_URL`.
