"""Text-to-speech via Amazon Polly (Hindi neural voice by default)."""

from functools import lru_cache

import boto3

from app.settings import get_settings


@lru_cache
def _client():
    return boto3.client("polly", region_name=get_settings().bedrock.region)


def synthesize(text: str, lang: str = "hi") -> bytes:
    cfg = get_settings().speech
    resp = _client().synthesize_speech(
        Text=text,
        OutputFormat="mp3",
        VoiceId=cfg.polly_voice_id,
        Engine=cfg.polly_engine,
        LanguageCode="hi-IN" if lang == "hi" else "en-IN",
    )
    return resp["AudioStream"].read()
