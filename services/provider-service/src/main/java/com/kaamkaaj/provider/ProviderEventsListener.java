package com.kaamkaaj.provider;

import com.kaamkaaj.common.events.EventPublisher;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Consumes subscription.changed (plan limits: categories, radius, photos), category.request.resolved
 * (complete a pending profile) and rating.updated (denormalised rating on the profile).
 */
@Component
@ConditionalOnProperty(prefix = "kaamkaaj.events", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ProviderEventsListener {

    private static final Logger log = LoggerFactory.getLogger(ProviderEventsListener.class);

    @SqsListener("${kaamkaaj.events.queue}")
    public void onEvent(String body, @Header(name = EventPublisher.EVENT_TYPE_HEADER, required = false) String type) {
        log.info("received {}: {}", type, body); // TODO: dispatch by type
    }
}
