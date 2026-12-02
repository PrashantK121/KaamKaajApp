package com.kaamkaaj.provider;

import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * Decides how a provider listing is shown based on last activity (docs/PRD.md §5.4).
 * Thresholds come from config (kaamkaaj.provider.freshness.*) so they can change without a rebuild.
 */
@Component
public class FreshnessPolicy {

    public enum Freshness { ACTIVE, NOT_RECENTLY_ACTIVE, HIDDEN }

    private final ProviderProperties.Freshness cfg;

    public FreshnessPolicy(ProviderProperties props) {
        this.cfg = props.freshness();
    }

    public Freshness evaluate(Instant lastActiveAt, Instant now) {
        if (lastActiveAt == null) {
            return Freshness.HIDDEN;
        }
        long idleDays = Duration.between(lastActiveAt, now).toDays();
        if (idleDays >= cfg.hideAfterDays()) {
            return Freshness.HIDDEN;
        }
        if (idleDays >= cfg.inactiveBadgeDays()) {
            return Freshness.NOT_RECENTLY_ACTIVE;
        }
        return Freshness.ACTIVE;
    }
}
