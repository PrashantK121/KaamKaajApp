# ADR-0006: WhatsApp reverse-OTP login, no SMS

- **Status:** Accepted
- **Date:** 2026-12-02

## Context
SMS OTP has recurring cost. Target users already use WhatsApp heavily.

## Decision
Login by user-initiated WhatsApp message containing a one-time code (reverse OTP) received via the WhatsApp Cloud API webhook. Notifications via FCM push; WhatsApp templates only for critical business-initiated messages. Template OTP kept behind a feature flag as fallback.

## Consequences
Near-zero messaging cost; dependency on Meta's platform and pricing policy, to be reviewed before launch.
