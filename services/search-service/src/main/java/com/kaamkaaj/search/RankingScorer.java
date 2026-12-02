package com.kaamkaaj.search;

import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * score = w1·availableNow + w2·bayesianRating + w3·(1 − distance/radius) + w4·recency + w5·planBoost
 * (docs/ARCHITECTURE.md#search-ranking). Each term is normalised to 0..1.
 */
@Component
public class RankingScorer {

    /** Prior for the Bayesian average: new providers start near 3.5 stars instead of 0 or 5. */
    static final double PRIOR_MEAN = 3.5;
    static final int PRIOR_WEIGHT = 5;

    public record Candidate(boolean availableNow, double ratingAvg, int ratingCount, double distanceKm,
            double radiusKm, Instant lastActiveAt, double planBoost) {}

    private final SearchProperties props;

    public RankingScorer(SearchProperties props) {
        this.props = props;
    }

    public double score(Candidate c, Instant now) {
        SearchProperties.Weights w = props.weights();
        double bayes = (PRIOR_MEAN * PRIOR_WEIGHT + c.ratingAvg() * c.ratingCount()) / (PRIOR_WEIGHT + c.ratingCount());
        double rating = bayes / 5.0;
        double distance = c.radiusKm() <= 0 ? 0 : Math.max(0, 1 - c.distanceKm() / c.radiusKm());
        double idleDays = c.lastActiveAt() == null ? Double.MAX_VALUE : Duration.between(c.lastActiveAt(), now).toHours() / 24.0;
        double recency = Math.max(0, 1 - idleDays / props.notRecentlyActiveDays());
        return w.availableNow() * (c.availableNow() ? 1 : 0)
                + w.rating() * rating
                + w.distance() * distance
                + w.recency() * recency
                + w.planBoost() * Math.min(1, c.planBoost());
    }
}
