package com.kaamkaaj.payment;

import com.kaamkaaj.common.events.EventPublisher;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/** provider.verified -> start TRIAL (SubscriptionPolicy.trialEnd) and publish subscription.changed. */
@Component
@ConditionalOnProperty(prefix = "kaamkaaj.events", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentEventsListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventsListener.class);

    @SqsListener("${kaamkaaj.events.queue}")
    public void onEvent(String body, @Header(name = EventPublisher.EVENT_TYPE_HEADER, required = false) String type) {
        log.info("received {}: {}", type, body); // TODO: start trial on provider.verified
    }
}
