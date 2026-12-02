package com.kaamkaaj.search;

import com.kaamkaaj.common.events.EventPublisher;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/** Builds provider_index from provider.updated / provider.verified / rating.updated / subscription.changed. */
@Component
@ConditionalOnProperty(prefix = "kaamkaaj.events", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SearchIndexListener {

    private static final Logger log = LoggerFactory.getLogger(SearchIndexListener.class);

    @SqsListener("${kaamkaaj.events.queue}")
    public void onEvent(String body, @Header(name = EventPublisher.EVENT_TYPE_HEADER, required = false) String type) {
        log.info("received {}: {}", type, body); // TODO: upsert provider_index (idempotent by eventId)
    }
}
