"""Provider onboarding question script (docs/VOICE_ASSISTANT.md §A)."""

from dataclasses import dataclass


@dataclass(frozen=True)
class Question:
    slot: str
    prompt_hi: str
    prompt_en: str
    required: bool = True


QUESTIONS: list[Question] = [
    Question("name", "Aapka naam kya hai?", "What is your name?"),
    Question("categories", "Aap kya kaam karte hain?", "What work do you do?"),
    Question("locality", "Aap kis mohalle ya area mein rehte hain?", "Which area do you live in?"),
    Question("radius_km", "Kitni door tak kaam ke liye ja sakte hain?", "How far can you travel for work?"),
    Question("business_hours", "Aap kis samay se kis samay tak kaam karte hain?", "What are your working hours?"),
    Question("rates", "Aap aam taur par kitna charge karte hain?", "How much do you usually charge?"),
    Question("experience_years", "Kitne saal ka anubhav hai?", "How many years of experience do you have?"),
]


def confirmation_prompt(lang: str, value: str) -> str:
    if lang == "en":
        return f"You said: {value}. Is that correct?"
    return f"Aapne kaha: {value}. Kya yeh sahi hai?"
