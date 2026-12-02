package com.kaamkaaj.review;

import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;

/**
 * No bookings exist, so a rating is only allowed after the consumer actually contacted the provider
 * (logged contact event), and at most once per cooldown window per consumer–provider pair.
 */
@Component
public class RatingEligibility {

    @ConfigurationProperties(prefix = "kaamkaaj.review")
    public record ReviewProperties(@DefaultValue("30") int cooldownDays, @DefaultValue("0") int minMinutesAfterContact) {}

    public enum Result { ALLOWED, NO_CONTACT, TOO_SOON_AFTER_CONTACT, COOLDOWN }

    private final ReviewProperties props;

    public RatingEligibility(ReviewProperties props) {
        this.props = props;
    }

    public Result check(Instant lastContactAt, Instant lastRatingAt, Instant now) {
        if (lastContactAt == null) {
            return Result.NO_CONTACT;
        }
        if (Duration.between(lastContactAt, now).toMinutes() < props.minMinutesAfterContact()) {
            return Result.TOO_SOON_AFTER_CONTACT;
        }
        if (lastRatingAt != null && Duration.between(lastRatingAt, now).toDays() < props.cooldownDays()) {
            return Result.COOLDOWN;
        }
        return Result.ALLOWED;
    }
}
