"""Consumer voice assistant (docs/VOICE_ASSISTANT.md §B).

TODO(feature/consumer-assistant):
 - audio → Transcribe
 - Bedrock with tool-use: extract {category, location}, call the search tool (search-service via api-gateway), answer ONLY from results
 - Polly reply audio
"""

from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()


class AssistantQuery(BaseModel):
    text: str
    lat: float | None = None
    lng: float | None = None
    lang: str = "hi"


class AssistantReply(BaseModel):
    reply: str
    providers: list[dict] = []


@router.post("/query", response_model=AssistantReply)
def query(q: AssistantQuery) -> AssistantReply:
    return AssistantReply(reply="Abhi yeh suvidha taiyaar ho rahi hai.", providers=[])
