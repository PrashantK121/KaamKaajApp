# ADR-0010: Asynchronous events over AWS SNS + SQS

- **Status:** Accepted
- **Date:** 2026-12-03

## Context
Services must react to each other's changes (provider updated → search index; provider verified → trial; subscription changed → limits) without tight coupling, at low cost.

## Decision
Spring Cloud AWS. Each producing service publishes to its own SNS topic (`kaamkaaj-<env>-<domain>-events`, for example `kaamkaaj-prod-provider-events`) with an `eventType` attribute. Each consuming service has one SQS queue (plus a DLQ, maxReceiveCount 5) subscribed with raw delivery. Contracts live in `libs/common-events`. Locally this runs on LocalStack.

## Consequences
Pay-per-use and fully managed, with no Kafka cluster to run. Consumers must be idempotent. A transactional outbox is TODO for at-least-once publishing. If we later need event replay or streams, reconsider Kafka (MSK).
