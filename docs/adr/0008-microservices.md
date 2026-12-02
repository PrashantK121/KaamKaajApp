# ADR-0008: Microservice architecture (supersedes the single core-api of ADR-0002)

- **Status:** Accepted
- **Date:** 2026-12-03

## Context
The first skeleton had a single Spring Boot `core-api`. We want independent deployability and scaling per domain (search and auth traffic differ greatly from payments), clear ownership, and an isolated payment service.

## Decision
Split the backend into: api-gateway, auth-service, provider-service, catalog-service, search-service, review-service, payment-service and notification-service (Spring Boot 4.2, Java 25, Spring Cloud 2026.0), plus the existing Python ai-service. It's a Maven multi-module build (`services/pom.xml`) with shared libs `common-web` (security, correlation id) and `common-events` (event contracts, SNS publisher). Each service owns its data and exposes it only through its API and events.

## Consequences
More moving parts (8 Java services) and eventual consistency between services. The cost is kept down with one generic Helm chart, one Dockerfile, one Terraform `for_each`, and shared libs. ADR-0002's language and framework choice still stands.
