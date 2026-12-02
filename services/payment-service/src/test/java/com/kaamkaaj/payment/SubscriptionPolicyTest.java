package com.kaamkaaj.payment;

import static org.assertj.core.api.Assertions.assertThat;

import com.kaamkaaj.payment.SubscriptionPolicy.PaymentProperties;
import com.kaamkaaj.payment.SubscriptionPolicy.Status;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SubscriptionPolicyTest {

    private final SubscriptionPolicy policy = new SubscriptionPolicy(new PaymentProperties(90, 7, "FREE", "PRO"));
    private final Instant verifiedAt = Instant.parse("2026-12-01T00:00:00Z");

    @Test
    void trialLastsThreeMonths() {
        assertThat(policy.trialEnd(verifiedAt)).isEqualTo(Instant.parse("2027-03-01T00:00:00Z"));
    }

    @Test
    void unpaidProviderGetsGraceThenLapsesToFree() {
        Instant end = policy.trialEnd(verifiedAt);
        assertThat(policy.statusAfterPeriodEnd(end, end.plus(Duration.ofDays(3)))).isEqualTo(Status.PAST_DUE);
        assertThat(policy.statusAfterPeriodEnd(end, end.plus(Duration.ofDays(8)))).isEqualTo(Status.LAPSED);
        assertThat(policy.fallbackPlan()).isEqualTo("FREE");
    }
}
