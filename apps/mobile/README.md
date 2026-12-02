# KaamKaaj mobile (Expo)

One app, two modes: **consumer** (search / voice assistant) and **provider** (voice onboarding, availability, subscription).

```bash
npm install
npx expo install --fix   # align native module versions with the installed Expo SDK
npx expo start
```

- `src/screens/{auth,consumer,provider}` — screens
- `src/features/{auth,voice}` — WhatsApp reverse-OTP login, mic/recording
- `src/i18n` — `hi.json` (default) and `en.json`; every user-facing string goes here
- `src/api` — thin fetch client; types mirror `docs/api/openapi.yaml`

Backend URL: `app.json → expo.extra.apiBaseUrl` = the **api-gateway** (10.0.2.2 = host machine from the Android emulator). All `/v1/**` and `/ai/**` calls go through it.
