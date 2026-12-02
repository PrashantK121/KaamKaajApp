# ai-service (Python · FastAPI)

Stateless voice & AI layer: **Transcribe** (speech→text), **Bedrock / Claude** (slot extraction, dialogue), **Polly** (text→speech).
Never touches the database — reads/writes through the api-gateway (provider, catalog, search services).

```bash
pip install -e ".[dev]"
uvicorn app.main:app --reload --port 8000
pytest
```

- `app/onboarding/` — provider onboarding question script + confirm/repeat state machine
- `app/routers/` — `/ai/v1/onboarding/*`, `/ai/v1/assistant/*`
- `app/bedrock/`, `app/speech/` — AWS clients
- `app/prompts/` — prompts as files
- Config: `app/settings.py` defaults, overridden by mounted `config/<env>/ai-service.yml` and `KK_*` env vars.
