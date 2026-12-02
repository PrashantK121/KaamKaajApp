# ADR-0003: Python FastAPI + Amazon Bedrock for the AI/voice layer

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
Voice onboarding and the consumer assistant need STT, LLM dialogue and TTS in Hindi and other Indian languages. Python has the strongest AI SDK ecosystem.

## Decision
A separate stateless `ai-service` (Python 3.12, FastAPI) running on EKS. Uses Amazon Bedrock (Claude) for intent/slot extraction and dialogue, Amazon Transcribe for STT, Amazon Polly for TTS. It accesses data only through the api-gateway (see ADR-0008).

## Consequences
Clear separation of AI from business logic; AI can scale and evolve independently. One extra service to operate. Running on EKS (rather than Lambda) keeps one deploy and config model for all services.
