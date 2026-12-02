"""Runtime settings.

Precedence: env vars (secrets) > mounted YAML file (ConfigMap, path in KAAMKAAJ_CONFIG_FILE) > defaults below.
Changing the mounted file only needs a pod restart, never an image rebuild (docs/CONFIG_MANAGEMENT.md).
"""

import os
from functools import lru_cache
from pathlib import Path
from typing import Any

import yaml
from pydantic import BaseModel
from pydantic_settings import BaseSettings, PydanticBaseSettingsSource, SettingsConfigDict


class BedrockSettings(BaseModel):
    region: str = "ap-south-1"
    # Placeholder: set the exact Bedrock model / cross-region inference-profile id (as listed in the
    # Bedrock console for ap-south-1) per env in config/<env>/ai-service.yml.
    model_id: str = "claude-sonnet-5-5"
    max_tokens: int = 512
    temperature: float = 0.2


class SpeechSettings(BaseModel):
    transcribe_languages: list[str] = ["hi-IN", "en-IN"]
    polly_voice_id: str = "Kajal"
    polly_engine: str = "neural"
    max_clip_seconds: int = 15
    media_bucket: str = "kaamkaaj-dev-media"


class OnboardingSettings(BaseModel):
    max_attempts_per_question: int = 3
    default_language: str = "hi"


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="KK_", env_nested_delimiter="__")

    env: str = "local"
    # Every call to the Java microservices goes through the api-gateway (routing + load balancing).
    gateway_base_url: str = "http://localhost:8080"
    bedrock: BedrockSettings = BedrockSettings()
    speech: SpeechSettings = SpeechSettings()
    onboarding: OnboardingSettings = OnboardingSettings()

    @classmethod
    def settings_customise_sources(
        cls,
        settings_cls: type[BaseSettings],
        init_settings: PydanticBaseSettingsSource,
        env_settings: PydanticBaseSettingsSource,
        dotenv_settings: PydanticBaseSettingsSource,
        file_secret_settings: PydanticBaseSettingsSource,
    ) -> tuple[Any, ...]:
        return (init_settings, env_settings, _yaml_source, file_secret_settings)


def _yaml_source() -> dict[str, Any]:
    path = os.getenv("KAAMKAAJ_CONFIG_FILE", "/etc/kaamkaaj/config.yml")
    p = Path(path)
    if not p.is_file():
        return {}
    return yaml.safe_load(p.read_text(encoding="utf-8")) or {}


@lru_cache
def get_settings() -> Settings:
    return Settings()
