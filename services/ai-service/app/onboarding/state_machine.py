"""Confirm/repeat onboarding state machine — pure logic, no I/O (easy to test).

START → ASK → (answer parsed) → CONFIRM → yes → next ASK / SUMMARY → yes → DONE
                                         → no  → ASK same slot (attempt+1)
attempts > max → FALLBACK_MANUAL
"""

from dataclasses import dataclass, field
from enum import StrEnum

from app.onboarding.questions import QUESTIONS, Question, confirmation_prompt


class Phase(StrEnum):
    ASK = "ASK"
    CONFIRM = "CONFIRM"
    SUMMARY = "SUMMARY"
    DONE = "DONE"
    FALLBACK_MANUAL = "FALLBACK_MANUAL"


@dataclass
class OnboardingSession:
    lang: str = "hi"
    max_attempts: int = 3
    index: int = 0
    phase: Phase = Phase.ASK
    attempts: int = 0
    pending_value: str | None = None
    answers: dict[str, str] = field(default_factory=dict)

    @property
    def current(self) -> Question | None:
        return QUESTIONS[self.index] if self.index < len(QUESTIONS) else None

    def prompt(self) -> str:
        if self.phase == Phase.ASK and self.current:
            return self.current.prompt_hi if self.lang == "hi" else self.current.prompt_en
        if self.phase == Phase.CONFIRM and self.pending_value is not None:
            return confirmation_prompt(self.lang, self.pending_value)
        if self.phase == Phase.SUMMARY:
            summary = ", ".join(f"{k}: {v}" for k, v in self.answers.items())
            return f"{summary}. Kya sab sahi hai?" if self.lang == "hi" else f"{summary}. Is everything correct?"
        if self.phase == Phase.DONE:
            return "Registration ho gaya. Dhanyavaad!" if self.lang == "hi" else "Registration complete. Thank you!"
        return "Koi baat nahi, aap likh kar bhar sakte hain." if self.lang == "hi" else "You can fill it manually."

    def on_answer(self, parsed_value: str | None) -> None:
        """Called with the slot value extracted from the user's speech (None if parsing failed)."""
        if self.phase != Phase.ASK:
            raise ValueError(f"unexpected answer in phase {self.phase}")
        if not parsed_value:
            self._retry()
            return
        self.pending_value = parsed_value
        self.phase = Phase.CONFIRM

    def on_confirm(self, yes: bool) -> None:
        if self.phase == Phase.CONFIRM:
            if yes and self.current and self.pending_value is not None:
                self.answers[self.current.slot] = self.pending_value
                self.index += 1
                self.attempts = 0
                self.pending_value = None
                self.phase = Phase.ASK if self.current else Phase.SUMMARY
            else:
                self.pending_value = None
                self._retry()
        elif self.phase == Phase.SUMMARY:
            # TODO: on "no", ask which field to change and jump to that slot.
            self.phase = Phase.DONE if yes else Phase.ASK
            if not yes:
                self.index = 0
        else:
            raise ValueError(f"unexpected confirmation in phase {self.phase}")

    def _retry(self) -> None:
        self.attempts += 1
        self.phase = Phase.FALLBACK_MANUAL if self.attempts >= self.max_attempts else Phase.ASK
