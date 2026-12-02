package com.kaamkaaj.review;

import static org.assertj.core.api.Assertions.assertThat;

import com.kaamkaaj.review.RatingEligibility.ReviewProperties;
import com.kaamkaaj.review.RatingEligibility.Result;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RatingEligibilityTest {

    private final RatingEligibility eligibility = new RatingEligibility(new ReviewProperties(30, 10));
    private final Instant now = Instant.parse("2026-12-02T10:00:00Z");

    @Test
    void cannotRateWithoutContact() {
        assertThat(eligibility.check(null, null, now)).isEqualTo(Result.NO_CONTACT);
    }

    @Test
    void canRateAfterContact() {
        assertThat(eligibility.check(now.minus(Duration.ofHours(2)), null, now)).isEqualTo(Result.ALLOWED);
    }

    @Test
    void cannotRateSecondsAfterTappingCall() {
        assertThat(eligibility.check(now.minus(Duration.ofMinutes(1)), null, now)).isEqualTo(Result.TOO_SOON_AFTER_CONTACT);
    }

    @Test
    void oneRatingPerCooldownWindow() {
        assertThat(eligibility.check(now.minus(Duration.ofDays(1)), now.minus(Duration.ofDays(5)), now))
                .isEqualTo(Result.COOLDOWN);
    }
}
