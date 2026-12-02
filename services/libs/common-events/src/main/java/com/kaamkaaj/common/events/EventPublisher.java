package com.kaamkaaj.common.events;

import io.awspring.cloud.sns.core.SnsTemplate;
import java.util.Map;

/**
 * Publishes domain events to this service's SNS topic (kaamkaaj.events.topic).
 * The {@code eventType} header becomes an SNS message attribute so SQS subscriptions can filter.
 * TODO: transactional outbox so events are not lost if the DB commit succeeds but SNS is down.
 */
public class EventPublisher {

    public static final String EVENT_TYPE_HEADER = "eventType";

    private final SnsTemplate sns;
    private final String topic;

    public EventPublisher(SnsTemplate sns, String topic) {
        this.sns = sns;
        this.topic = topic;
    }

    public void publish(DomainEvent event) {
        sns.convertAndSend(topic, event, Map.of(EVENT_TYPE_HEADER, event.type()));
    }
}
