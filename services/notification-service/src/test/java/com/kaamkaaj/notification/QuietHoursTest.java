package com.kaamkaaj.notification;

import static org.assertj.core.api.Assertions.assertThat;

import com.kaamkaaj.notification.QuietHours.NotificationProperties;
import java.time.Instant;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class QuietHoursTest {

    private final QuietHours quiet =
            new QuietHours(new NotificationProperties(LocalTime.of(21, 0), LocalTime.of(8, 0), "Asia/Kolkata"));

    @Test
    void lateNightIstIsQuiet() {
        assertThat(quiet.isQuiet(Instant.parse("2026-12-02T17:30:00Z"))).isTrue(); // 23:00 IST
        assertThat(quiet.isQuiet(Instant.parse("2026-12-02T00:30:00Z"))).isTrue(); // 06:00 IST
    }

    @Test
    void daytimeIstIsNotQuiet() {
        assertThat(quiet.isQuiet(Instant.parse("2026-12-02T05:30:00Z"))).isFalse(); // 11:00 IST
    }
}
