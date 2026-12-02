package com.kaamkaaj.core.provider;

import static org.assertj.core.api.Assertions.assertThat;

import com.kaamkaaj.core.common.config.KaamkaajProperties;
import com.kaamkaaj.core.provider.FreshnessPolicy.Freshness;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class FreshnessPolicyTest {

    private final FreshnessPolicy policy = new FreshnessPolicy(new KaamkaajProperties(
            new KaamkaajProperties.Freshness(15, 30), null, null, null, null, null));

    private final Instant now = Instant.parse("2026-12-02T10:00:00Z");

    @Test
    void recentlyActiveProviderIsActive() {
        assertThat(policy.evaluate(now.minus(Duration.ofDays(3)), now)).isEqualTo(Freshness.ACTIVE);
    }

    @Test
    void fifteenDaysIdleGetsBadge() {
        assertThat(policy.evaluate(now.minus(Duration.ofDays(15)), now)).isEqualTo(Freshness.NOT_RECENTLY_ACTIVE);
    }

    @Test
    void thirtyDaysIdleIsHidden() {
        assertThat(policy.evaluate(now.minus(Duration.ofDays(30)), now)).isEqualTo(Freshness.HIDDEN);
    }
}
