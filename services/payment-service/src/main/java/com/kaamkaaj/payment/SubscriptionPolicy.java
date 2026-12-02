package com.kaamkaaj.payment;

import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;

/**
 * Subscription lifecycle (docs/SUBSCRIPTIONS.md):
 * TRIAL (starts on provider.verified) -> ACTIVE (paid) -> PAST_DUE (grace) -> LAPSED (falls back to FREE plan).
 */
@Component
public class SubscriptionPolicy {

    @ConfigurationProperties(prefix = "kaamkaaj.payment")
    public record PaymentProperties(
            @DefaultValue("90") int trialDays,
            @DefaultValue("7") int graceDays,
            @DefaultValue("FREE") String fallbackPlan,
            @DefaultValue("PRO") String trialPlan) {}

    public enum Status { TRIAL, ACTIVE, PAST_DUE, LAPSED }

    private final PaymentProperties props;

    public SubscriptionPolicy(PaymentProperties props) {
        this.props = props;
    }

    public Instant trialEnd(Instant verifiedAt) {
        return verifiedAt.plus(Duration.ofDays(props.trialDays()));
    }

    /** Status after the paid/trial period ends without a successful payment. */
    public Status statusAfterPeriodEnd(Instant periodEnd, Instant now) {
        if (now.isBefore(periodEnd)) {
            throw new IllegalArgumentException("period not over");
        }
        return now.isBefore(periodEnd.plus(Duration.ofDays(props.graceDays()))) ? Status.PAST_DUE : Status.LAPSED;
    }

    public String fallbackPlan() {
        return props.fallbackPlan();
    }

    public String trialPlan() {
        return props.trialPlan();
    }
}
