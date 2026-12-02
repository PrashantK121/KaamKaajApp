# Provider subscriptions

- **Consumers: always free.**
- **Providers:** 3-month free trial (`kaamkaaj.payment.trial-days = 90`, payment-service), starting on profile verification. Then paid plans.
- Payment gateway: **Razorpay Subscriptions** (UPI AutoPay mandates, cards). Webhooks → api-gateway → **payment-service** (`/v1/webhooks/razorpay`), which publishes `subscription.changed`.

## Draft plan matrix (TBD — prices are placeholders)
| Feature | Free (after trial lapses) | Basic | Pro | Max Pro |
|---|---|---|---|---|
| Listed in search | ✅ (lower rank) | ✅ | ✅ | ✅ |
| Categories | 1 | 2 | 4 | unlimited |
| Service radius | 3 km | 10 km | 20 km | 50 km |
| Photos / work samples | 1 | 3 | 10 | 25 |
| Verified badge | — | ✅ | ✅ | ✅ |
| Ranking boost | — | — | small | high |
| Profile insights (views, contact taps) | — | basic | full | full |
| Price / month | ₹0 | ₹TBD | ₹TBD | ₹TBD |

Plan limits are **data** (`plan` table) + config, not code — they can be tuned without a release.

## Lifecycle
`TRIAL → ACTIVE → PAST_DUE (grace N days) → LAPSED (falls to Free tier) → ACTIVE (on payment)`
