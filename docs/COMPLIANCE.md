# Compliance & privacy (India)

Applies: **Digital Personal Data Protection Act, 2023 (DPDP)** and rules, IT Act 2000, RBI rules for recurring payments (handled by Razorpay).

## Principles
- **Consent first:** clear, spoken + written consent before recording voice, collecting location, or ID photos. Consent records stored (who, what, when, version).
- **Data minimisation:** never store Aadhaar numbers; ID photos only for verification, stored encrypted in S3, access-logged, deleted N days after verification (configurable).
- **Voice clips:** used for transcription; retained ≤30 days (configurable) for quality, then deleted. Transcripts kept as profile data.
- **Data residency:** all data in AWS ap-south-1.
- **User rights:** in-app "Delete my account" + data export; grievance officer contact in app.
- **Provider phone numbers** are public by design (directory) — consent screen must say so explicitly.
- **Security:** TLS everywhere, encryption at rest (RDS, S3, Redis), least-privilege IAM (IRSA), secrets in Secrets Manager, audit log for admin actions.

## TODO before launch
- [ ] Privacy policy & terms (Hindi + English)
- [ ] Appoint grievance officer
- [ ] Data retention jobs implemented
- [ ] Breach response runbook
