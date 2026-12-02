# WhatsApp login & notifications

Goal: **no SMS spend.** Identity = verified WhatsApp number.

## Reverse-OTP login (primary)

```mermaid
sequenceDiagram
  participant App
  participant Core as auth-service (via api-gateway)
  participant WA as WhatsApp (user's phone)
  participant Meta as WhatsApp Cloud API

  App->>Core: POST /v1/auth/whatsapp/challenge {phone?}
  Core-->>App: {challengeId, code: "4821", waLink: "https://wa.me/<biz>?text=KAAMKAAJ%20LOGIN%204821"}
  App->>WA: open waLink (prefilled message)
  WA->>Meta: user taps Send
  Meta->>Core: webhook: message from +91XXXXXXXXXX "KAAMKAAJ LOGIN 4821"
  Core->>Core: match code → challenge verified, phone = sender
  Core->>Meta: free-form reply "Login ho gaya ✅" (inside free service window)
  App->>Core: GET /v1/auth/whatsapp/challenge/{id} (poll / push)
  Core-->>App: {status: VERIFIED, accessToken, refreshToken}
```

- The user **starts** the conversation → opens Meta's customer service window; replies in that window are free-form and currently free.
- Challenge TTL: `kaamkaaj.auth.challenge-ttl-seconds` (default 300). Codes single-use, rate-limited per device/IP.
- Webhook verifies Meta's `X-Hub-Signature-256`.

## Fallback
Standard OTP via a WhatsApp **authentication template** (business-initiated, small per-message cost). Enabled by flag `kaamkaaj.auth.template-otp-enabled` (default false).

## Notifications
| Event | Channel | Cost |
|---|---|---|
| Category request approved, profile verified | FCM push (+ WhatsApp if within service window) | free |
| Subscription expiring / payment failed | WhatsApp utility template + push | paid template |
| Inactive 15 days nudge | FCM push first; WhatsApp template only if push not delivered | mostly free |

> ⚠️ Meta's WhatsApp pricing changes periodically. Re-verify current rules for the India market before launch.
