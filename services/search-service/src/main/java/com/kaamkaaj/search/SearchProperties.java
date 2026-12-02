package com.kaamkaaj.search;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** kaamkaaj.search.* — ranking weights are tunable per env without a rebuild. */
@ConfigurationProperties(prefix = "kaamkaaj.search")
public record SearchProperties(
        @DefaultValue("10") double defaultRadiusKm,
        @DefaultValue("50") double maxRadiusKm,
        @DefaultValue("15") int notRecentlyActiveDays,
        @DefaultValue Weights weights) {

    public record Weights(
            @DefaultValue("0.30") double availableNow,
            @DefaultValue("0.30") double rating,
            @DefaultValue("0.25") double distance,
            @DefaultValue("0.10") double recency,
            @DefaultValue("0.05") double planBoost) {}
}
