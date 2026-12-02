package com.kaamkaaj.search;

import static org.assertj.core.api.Assertions.assertThat;

import com.kaamkaaj.search.RankingScorer.Candidate;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RankingScorerTest {

    private final RankingScorer scorer = new RankingScorer(new SearchProperties(10, 50, 15,
            new SearchProperties.Weights(0.30, 0.30, 0.25, 0.10, 0.05)));
    private final Instant now = Instant.parse("2026-12-02T10:00:00Z");

    @Test
    void availableNowBeatsOtherwiseEqualProvider() {
        Candidate free = new Candidate(true, 4.0, 10, 2, 10, now.minus(Duration.ofDays(1)), 0);
        Candidate busy = new Candidate(false, 4.0, 10, 2, 10, now.minus(Duration.ofDays(1)), 0);
        assertThat(scorer.score(free, now)).isGreaterThan(scorer.score(busy, now));
    }

    @Test
    void manyGoodReviewsBeatOnePerfectReview() {
        Candidate proven = new Candidate(false, 4.6, 80, 3, 10, now, 0);
        Candidate lucky = new Candidate(false, 5.0, 1, 3, 10, now, 0);
        assertThat(scorer.score(proven, now)).isGreaterThan(scorer.score(lucky, now));
    }

    @Test
    void longInactiveProviderLosesRecencyPoints() {
        Candidate active = new Candidate(false, 4.0, 10, 2, 10, now, 0);
        Candidate stale = new Candidate(false, 4.0, 10, 2, 10, now.minus(Duration.ofDays(20)), 0);
        assertThat(scorer.score(active, now)).isGreaterThan(scorer.score(stale, now));
    }
}
