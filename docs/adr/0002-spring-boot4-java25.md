# ADR-0002: Spring Boot 4 on Java 25 for the backend (service split: see ADR-0008)

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
Core business logic needs a mature, strongly-typed framework with good PostgreSQL/PostGIS, security and observability support.

## Decision
Spring Boot 4.2.x on Java 25 (current LTS), Maven, Spring Data JPA + Hibernate Spatial, Flyway, Spring Security (JWT resource server), Actuator. Virtual threads enabled.

## Consequences
Long-term support on Java 25 until at least 2031. Non-LTS releases (26, 27) are skipped; upgrade at the next LTS.
