package com.kaamkaaj.core.common.config;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * All business tunables live here so they can be changed via the mounted ConfigMap
 * (config/&lt;env&gt;/core-api.yml) with a restart only — never a rebuild.
 * See docs/CONFIG_MANAGEMENT.md for the property catalogue.
 */
@ConfigurationProperties(prefix = "kaamkaaj")
public record KaamkaajProperties(
        @DefaultValue Freshness freshness,
        @DefaultValue Availability availability,
        @DefaultValue Rating rating,
        @DefaultValue Subscription subscription,
        @DefaultValue Search search,
        @DefaultValue Auth auth) {

    public record Freshness(
            @DefaultValue("15") int inactiveBadgeDays,
            @DefaultValue("30") int hideAfterDays) {}

    public enum AutoExpire { END_OF_DAY, HOURS }

    public record Availability(
            @DefaultValue("END_OF_DAY") AutoExpire autoExpire,
            @DefaultValue("8") int expireHours,
            @DefaultValue("Asia/Kolkata") String zone) {}

    public record Rating(@DefaultValue("30") int cooldownDays) {}

    public record Subscription(@DefaultValue("90") int trialDays, @DefaultValue("7") int graceDays) {}

    public record Search(
            @DefaultValue("10") double defaultRadiusKm,
            @DefaultValue("50") double maxRadiusKm,
            Map<String, Double> weights) {}

    public record Auth(
            @DefaultValue("300") int challengeTtlSeconds,
            @DefaultValue("false") boolean templateOtpEnabled,
            @DefaultValue("KAAMKAAJ LOGIN") String loginKeyword) {}
}
