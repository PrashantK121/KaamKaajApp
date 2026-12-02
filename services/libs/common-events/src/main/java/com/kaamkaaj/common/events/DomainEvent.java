package com.kaamkaaj.common.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Every event published on SNS. Contracts live ONLY in this module so producers and consumers agree.
 * Events carry ids + the minimum data consumers need; consumers call the owner's API for more.
 */
public sealed interface DomainEvent permits Events.UserRegistered, Events.ProviderUpdated, Events.ProviderVerified,
        Events.CategoryRequestResolved, Events.RatingUpdated, Events.ReportCreated, Events.SubscriptionChanged {

    /** Stable type name, sent as the {@code eventType} message attribute (used for SNS filter policies). */
    String type();

    UUID eventId();

    Instant occurredAt();
}
