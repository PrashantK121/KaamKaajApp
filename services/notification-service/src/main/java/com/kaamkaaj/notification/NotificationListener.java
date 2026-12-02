package com.kaamkaaj.notification;

import com.kaamkaaj.common.events.EventPublisher;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Turns events into messages. Channel rule (docs/WHATSAPP_LOGIN.md): FCM push first (free);
 * WhatsApp free-form only inside the 24h service window; paid WhatsApp templates only for critical events
 * (subscription expiring / payment failed). Respects QuietHours for non-urgent nudges.
 * TODO: WhatsAppClient (Cloud API), FcmClient, scheduled inactivity nudges (15 days).
 */
@Component
@ConditionalOnProperty(prefix = "kaamkaaj.events", name = "enabled", havingValue = "true", matchIfMissing = true)
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @SqsListener("${kaamkaaj.events.queue}")
    public void onEvent(String body, @Header(name = EventPublisher.EVENT_TYPE_HEADER, required = false) String type) {
        log.info("received {}: {}", type, body);
    }
}
