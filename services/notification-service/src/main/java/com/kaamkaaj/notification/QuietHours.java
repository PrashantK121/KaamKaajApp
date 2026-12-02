package com.kaamkaaj.notification;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;

/** Non-urgent nudges (inactivity, plan reminders) are held during quiet hours (local time). */
@Component
public class QuietHours {

    @ConfigurationProperties(prefix = "kaamkaaj.notification")
    public record NotificationProperties(
            @DefaultValue("21:00") LocalTime quietStart,
            @DefaultValue("08:00") LocalTime quietEnd,
            @DefaultValue("Asia/Kolkata") String zone) {}

    private final NotificationProperties props;

    public QuietHours(NotificationProperties props) {
        this.props = props;
    }

    public boolean isQuiet(Instant at) {
        LocalTime t = at.atZone(ZoneId.of(props.zone())).toLocalTime();
        LocalTime start = props.quietStart();
        LocalTime end = props.quietEnd();
        return start.isAfter(end)
                ? !t.isBefore(start) || t.isBefore(end)   // window crosses midnight
                : !t.isBefore(start) && t.isBefore(end);
    }
}
