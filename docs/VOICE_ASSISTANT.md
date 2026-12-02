# Voice assistant

Voice is an **assist**, not the only way. Every voice flow has a manual equivalent in the UI. Voice exists so that people uncomfortable with phones (low literacy, elderly) can use KaamKaaj easily.

## A. Provider voice onboarding

### Principles
- One question at a time, short sentences, Hindi by default (language picked by audio at start).
- **Confirm/repeat loop:** after each answer the app repeats what it understood — *"Aapne kaha: Plumber. Kya yeh sahi hai?"* — and continues only on a yes (*"haan", "theek hai", "sahi hai"*). On no → asks the same question again. After 3 failed attempts → offer manual input or "ask someone for help" (assisted mode).
- Final summary read back in full before submit.
- Session is resumable (draft saved after each confirmed answer).

### Question script (v0)
| # | Slot | Prompt (hi) | Parsing |
|---|---|---|---|
| 1 | `name` | "Aapka naam kya hai?" | free text |
| 2 | `categories` | "Aap kya kaam karte hain?" | map to catalog via Bedrock; unknown → category request |
| 3 | `locality` | "Aap kis mohalle / area mein rehte hain?" | text + GPS permission |
| 4 | `radiusKm` | "Kitni door tak kaam ke liye ja sakte hain?" | number (km) |
| 5 | `businessHours` | "Aap kis samay se kis samay tak kaam karte hain?" | time range, days |
| 6 | `rates` | "Aap aam taur par kitna charge karte hain?" | amount + unit (per visit / hour / day) |
| 7 | `experienceYears` | "Kitne saal ka anubhav hai?" | number |
| 8 | `photo` | "Ab apni ek photo lijiye" | camera |
| 9 | `idPhoto` (optional) | "Verified badge ke liye ID ki photo de sakte hain" | camera, no Aadhaar number stored |

### State machine
```
START → ASK(slot) → LISTEN → PARSE → CONFIRM → (yes) → next slot / SUMMARY
                                 ↑        └── (no) ──► ASK(slot) [attempt+1]
                                 └── parse failed ───► ASK(slot) [attempt+1]
attempt > 3 → FALLBACK_MANUAL
SUMMARY → (yes) → SUBMIT → DONE   |  (no) → "Kya badalna hai?" → ASK(slot)
```
Implemented in `services/ai-service/app/onboarding/state_machine.py`.

## B. Consumer assistant

- Mic button on the home screen. Example: *"Mujhe parcel ek jagah se doosri jagah bhejna hai."*
- Bedrock extracts `{intent: find_provider, category: delivery, location?, when?}`; asks a follow-up only for missing required slots (e.g., location if GPS is off).
- Calls search-service (through the api-gateway), speaks + shows top 3–5 results.
- Follow-ups: *"Sabse achha kaun hai?"* → recommends top by bayesian rating + review sentiment; *"Usko call karo"* → opens dialer (user confirms).
- Never invents providers — answers only from search results (tool-use / grounded responses).

## Tech
- STT: Amazon Transcribe (`hi-IN`, `en-IN`; more Indian languages as supported).
- NLU/dialogue: Amazon Bedrock, Claude model (model id is config: `ai.bedrock.model-id`).
- TTS: Amazon Polly (`Kajal` neural voice, hi-IN / en-IN). Common prompts pre-synthesized and cached in S3/app bundle to save cost and work on slow networks.
- Audio: mobile records short clips (opus/m4a, ≤15s) and uploads; streaming can come later.
