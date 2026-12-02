package com.kaamkaaj.provider;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** kaamkaaj.provider.* — changeable per env via config/&lt;env&gt;/provider-service.yml (restart only). */
@ConfigurationProperties(prefix = "kaamkaaj.provider")
public record ProviderProperties(@DefaultValue Freshness freshness, @DefaultValue Availability availability) {

    public record Freshness(
            @DefaultValue("15") int inactiveBadgeDays,
            @DefaultValue("30") int hideAfterDays) {}

    public enum AutoExpire { END_OF_DAY, HOURS }

    public record Availability(
            @DefaultValue("END_OF_DAY") AutoExpire autoExpire,
            @DefaultValue("8") int expireHours,
            @DefaultValue("Asia/Kolkata") String zone) {}
}
