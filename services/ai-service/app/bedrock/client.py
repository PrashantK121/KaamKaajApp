"""Thin wrapper over Amazon Bedrock Converse API (Claude). Model id comes from config, never hard-coded."""

from functools import lru_cache
from importlib import resources

import boto3

from app.settings import get_settings


@lru_cache
def _client():
    return boto3.client("bedrock-runtime", region_name=get_settings().bedrock.region)


def load_prompt(name: str) -> str:
    return resources.files("app.prompts").joinpath(f"{name}.md").read_text(encoding="utf-8")


def converse(system_prompt: str, user_text: str) -> str:
    cfg = get_settings().bedrock
    resp = _client().converse(
        modelId=cfg.model_id,
        system=[{"text": system_prompt}],
        messages=[{"role": "user", "content": [{"text": user_text}]}],
        inferenceConfig={"maxTokens": cfg.max_tokens, "temperature": cfg.temperature},
    )
    return resp["output"]["message"]["content"][0]["text"]


def extract_slot(slot: str, transcript: str, lang: str = "hi") -> str:
    """TODO: return structured JSON (tool-use) instead of free text; map categories to catalog ids."""
    return converse(load_prompt("slot_extraction"), f"slot={slot}\nlang={lang}\ntranscript={transcript}")
