from fastapi import FastAPI

from app.routers import assistant, onboarding
from app.settings import get_settings

app = FastAPI(title="KaamKaaj AI service", version="0.1.0")
app.include_router(onboarding.router, prefix="/ai/v1/onboarding", tags=["voice-onboarding"])
app.include_router(assistant.router, prefix="/ai/v1/assistant", tags=["assistant"])


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP", "env": get_settings().env}
