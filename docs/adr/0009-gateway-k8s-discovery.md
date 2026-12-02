# ADR-0009: Spring Cloud Gateway + Kubernetes-native discovery and load balancing

- **Status:** Accepted
- **Date:** 2026-12-03

## Context
Clients need one entry point, and calls inside the cluster need load balancing across pods. Eureka would duplicate what Kubernetes already provides.

## Decision
`api-gateway` is Spring Cloud Gateway (server-webmvc). Routes are configuration (`config/<env>/api-gateway.yml`), so changing one needs a restart, never a rebuild. Targets are `lb://<service>`, resolved by Spring Cloud LoadBalancer. On EKS the instances come from Spring Cloud Kubernetes discovery (POD mode, RBAC via the Helm `rbac.discovery` value); locally from `spring.cloud.discovery.client.simple`. The AWS ALB is the edge load balancer, in front of the gateway only. There's no Eureka.

## Consequences
The gateway and any service using `lb://` need read RBAC on services and endpoints. A downed upstream returns 503 (`UpstreamErrorHandler`). Resilience4j is on the classpath for circuit breakers (TODO: per-route config).
