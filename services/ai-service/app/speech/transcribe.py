"""Speech-to-text via Amazon Transcribe.

TODO(feature/voice-onboarding): use Transcribe streaming (amazon-transcribe SDK) for low latency on short clips;
batch jobs (S3 upload + StartTranscriptionJob) are the simple fallback. Language: hi-IN / en-IN with
IdentifyLanguage over settings.speech.transcribe_languages.
"""


def transcribe(audio: bytes, lang: str = "hi") -> str:
    raise NotImplementedError("speech pipeline not implemented yet")
