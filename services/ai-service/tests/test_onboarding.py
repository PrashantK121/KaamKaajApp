from fastapi.testclient import TestClient

from app.main import app
from app.onboarding.questions import QUESTIONS
from app.onboarding.state_machine import OnboardingSession, Phase

client = TestClient(app)


def test_health():
    assert client.get("/health").json()["status"] == "UP"


def test_confirm_moves_to_next_question():
    s = OnboardingSession()
    s.on_answer("Ramesh")
    assert s.phase == Phase.CONFIRM
    assert "Ramesh" in s.prompt()
    s.on_confirm(True)
    assert s.answers["name"] == "Ramesh"
    assert s.current.slot == "categories"


def test_rejection_repeats_question_then_falls_back():
    s = OnboardingSession(max_attempts=2)
    s.on_answer("Rmesh")
    s.on_confirm(False)
    assert s.phase == Phase.ASK and s.current.slot == "name"
    s.on_answer(None)
    assert s.phase == Phase.FALLBACK_MANUAL


def test_full_flow_reaches_done_via_api():
    sid = client.post("/ai/v1/onboarding/sessions", json={"lang": "hi"}).json()["session_id"]
    for _ in QUESTIONS:
        client.post(f"/ai/v1/onboarding/sessions/{sid}/answer", json={"text": "value"})
        client.post(f"/ai/v1/onboarding/sessions/{sid}/answer", json={"text": "haan"})
    assert client.post(f"/ai/v1/onboarding/sessions/{sid}/answer", json={"text": "haan"}).json()["phase"] == "DONE"
