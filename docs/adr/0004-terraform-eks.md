# ADR-0004: Terraform for infra and deployment, Docker + EKS runtime

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
We deploy on AWS and want one declarative tool for infrastructure and application rollout; services are containerised.

## Decision
Terraform manages AWS (VPC, EKS, RDS, Redis, S3, ECR, Secrets Manager) and app workloads via the `helm` provider, with `image_tag` as an input. GitHub Actions runs CI and invokes Terraform with OIDC-assumed roles. Remote state in S3 with DynamoDB locking. Region ap-south-1.

## Consequences
Full environment reproducibility. Terraform must be the only path to change cluster workloads (no manual kubectl edits).
