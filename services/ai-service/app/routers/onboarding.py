"""Voice onboarding endpoints.

TODO(feature/voice-onboarding):
 - persist sessions in Redis (stateless pods) instead of the in-memory dict
 - accept audio (multipart) → Transcribe → Bedrock slot extraction → Polly reply audio
 - on DONE: POST /v1/providers (provider-service) via api-gateway; unknown category → /v1/category-requests (catalog-service)
"""

import uuid

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel

from app.onboarding.state_machine import OnboardingSession, Phase
from app.settings import get_settings

router = APIRouter()
_sessions: dict[str, OnboardingSession] = {}


class StartRequest(BaseModel):
    lang: str = "hi"


class TurnRequest(BaseModel):
    text: str  # transcript for now; audio upload comes with the speech pipeline


class TurnResponse(BaseModel):
    session_id: str
    phase: str
    prompt: str
    answers: dict[str, str]


def _resp(sid: str, s: OnboardingSession) -> TurnResponse:
    return TurnResponse(session_id=sid, phase=s.phase, prompt=s.prompt(), answers=s.answers)


@router.post("/sessions", response_model=TurnResponse, status_code=201)
def start(req: StartRequest) -> TurnResponse:
    sid = str(uuid.uuid4())
    s = OnboardingSession(lang=req.lang, max_attempts=get_settings().onboarding.max_attempts_per_question)
    _sessions[sid] = s
    return _resp(sid, s)


@router.post("/sessions/{sid}/answer", response_model=TurnResponse)
def answer(sid: str, req: TurnRequest) -> TurnResponse:
    s = _sessions.get(sid)
    if s is None:
        raise HTTPException(404, "session not found")
    if s.phase in (Phase.DONE, Phase.FALLBACK_MANUAL):
        return _resp(sid, s)
    if s.phase == Phase.ASK:
        s.on_answer(req.text.strip() or None)  # TODO: Bedrock slot extraction
    else:
        s.on_confirm(_is_yes(req.text))  # TODO: Bedrock yes/no classification
    return _resp(sid, s)


_YES = {"haan", "ha", "han", "haa", "theek hai", "sahi hai", "yes", "ok", "haan ji"}


def _is_yes(text: str) -> bool:
    return text.strip().lower() in _YES
