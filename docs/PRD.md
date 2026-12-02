# KaamKaaj — Product Requirements (DRAFT v0.1)

> Status: skeleton. Sections marked **TBD** are to be detailed in later iterations.

## 1. Problem
In tier-3 Indian cities, finding a reliable electrician, plumber, house helper or delivery helper happens by word of mouth. Existing platforms (Justdial, Google Business) are complex to join, text-heavy, and not built for providers with low literacy. Providers lose work; consumers waste time calling people who are unavailable or no longer in business.

## 2. Vision
A **voice-first, extremely simple local directory**: any provider can list themselves just by talking, and any consumer can find a trusted, *currently active* provider nearby in seconds — by searching manually or by asking.

## 3. Non-goals (explicit)
- ❌ No bookings, scheduling, or job tracking.
- ❌ No payments between consumers and providers. Price is negotiated directly.
- ❌ No SMS. All messaging via WhatsApp + push.
- ❌ No charge to consumers, ever.

## 4. Personas
| Persona | Description | Key needs |
|---|---|---|
| **Ramesh, electrician (provider)** | 38, basic smartphone, reads little, speaks Hindi/local dialect | Register without typing; be found by nearby customers; low/no cost |
| **Sunita, house helper (provider)** | 30, shared phone, uses WhatsApp voice notes | Simple availability control; safety; trust |
| **Amit, consumer** | 28, comfortable with apps | Fast search, ratings, call directly |
| **Kamla ji, consumer** | 62, not comfortable with apps | Just *ask* for what she needs by voice |
| **Support agent (internal)** | Uses admin panel | Verify providers, handle new category requests, moderate reports |

## 5. Core user journeys
### 5.1 Provider voice onboarding
1. Install app → choose language (audio prompt) → "Main kaam deta hoon" (I provide services).
2. WhatsApp login (reverse OTP — see `WHATSAPP_LOGIN.md`).
3. Voice Q&A, one question at a time, each answer repeated back for confirmation:
   name → service category(ies) → area/locality (+ GPS) → service radius → business hours → typical rates → years of experience → photo (camera) → ID photo (optional for verified badge).
4. Summary read back → "Haan, theek hai" → profile submitted → pending verification.
5. If the spoken category does not exist → **category request** to support; provider notified when approved.
- Manual (form) onboarding available for the same steps. Field agents can onboard on behalf of a provider (assisted mode).

### 5.2 Consumer manual search (primary)
Open app → WhatsApp login → category grid (icons) or text search → list of nearby providers sorted by *available now*, rating, distance, recency → provider detail (photo, categories, rate card, hours, rating, reviews) → **Call** / **WhatsApp** buttons.

### 5.3 Consumer voice assistant (optional assist)
Tap mic → "Mujhe parcel ek jagah se doosri jagah bhejna hai" → assistant confirms need + location → shows top providers → "Sabse achha kaun hai?" → assistant recommends the best by rating & feedback → consumer taps Call/WhatsApp.

### 5.4 Availability & freshness
- Business hours set at onboarding; editable anytime.
- **"Main abhi available hoon"** toggle → listed as *Available now*; auto-expires end of day (configurable).
- Inactive 15 days → "Not recently active" badge + lower rank + nudge. Inactive 30 days → hidden until reactivated. (Thresholds are config.)

### 5.5 Ratings & reviews
- A consumer can rate only after tapping Call/WhatsApp on that provider (contact event), max one rating per pair per 30 days (configurable).
- Ratings: 1–5 stars + optional voice/text comment + quick tags ("On time", "Fair price").
- Report listing (wrong number, fraud, abuse) → admin moderation queue.

### 5.6 Provider subscription
- 3-month free trial from verification date. Then plans — see `SUBSCRIPTIONS.md`.
- Payments via Razorpay (UPI AutoPay). Lapsed → limited free tier.

## 6. Functional requirements (MVP) — TBD detail
- FR-1 WhatsApp reverse-OTP login for both roles.
- FR-2 Voice onboarding with confirm/repeat loop, Hindi + English (MVP), more languages later.
- FR-3 Category catalog with icons; category request workflow.
- FR-4 Geo search (radius) + text search + filters (category, available now, rating).
- FR-5 Provider detail with Call / WhatsApp deep links; contact events logged.
- FR-6 Ratings, reviews, reporting.
- FR-7 Availability toggle, business hours, freshness rules.
- FR-8 Subscriptions & entitlements.
- FR-9 Admin panel: verification, category requests, moderation, subscriptions.
- FR-10 Push notifications (FCM) + WhatsApp templates for critical events.

## 7. Non-functional requirements
- Works on Android 8+, 2 GB RAM devices, 2G/3G networks; APK < 30 MB target.
- Hindi-first UI, icon-led, large touch targets, audio prompts.
- p95 search latency < 500 ms.
- Data residency in India (AWS ap-south-1). DPDP Act 2023 compliance.
- Config changes deploy without rebuild (`CONFIG_MANAGEMENT.md`).

## 8. Success metrics
- Provider onboarding completion rate (voice funnel drop-off per question).
- # active providers (active in last 15 days) per city.
- Consumer searches → contact taps conversion.
- Trial → paid conversion after month 3.

## 9. Open questions
- [ ] Launch city / cities?
- [ ] Languages after Hindi & English (Bhojpuri, Marathi, Bengali…)?
- [ ] Final plan matrix & prices (Basic / Pro / Max Pro).
- [ ] Is ID verification mandatory for listing or only for the "verified" badge?
- [ ] Should providers' phone numbers be masked (proxy) or shown directly?
- [ ] Field-agent assisted onboarding incentive model.
- [ ] Safety features for house-help category (e.g., emergency contact share).
