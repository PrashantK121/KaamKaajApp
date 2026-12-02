package com.kaamkaaj.common.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event catalogue (docs/ARCHITECTURE.md#events). Topic = producing service.
 *
 * <pre>
 * topic            event                       consumers
 * auth-events      user.registered             notification
 * provider-events  provider.updated            search
 *                  provider.verified           search, payment (starts trial), notification
 * catalog-events   category.request.resolved   provider, notification
 * review-events    rating.updated              search, provider
 *                  report.created              notification (support alert)
 * payment-events   subscription.changed        provider (limits), search (boost), notification
 * </pre>
 */
public final class Events {

    private Events() {}

    public record UserRegistered(UUID eventId, Instant occurredAt, UUID userId, String role, String lang)
            implements DomainEvent {
        public String type() { return "user.registered"; }
    }

    public record ProviderUpdated(UUID eventId, Instant occurredAt, UUID providerId, List<String> categoryIds,
            Double lat, Double lng, double serviceRadiusKm, boolean availableNow, Instant lastActiveAt)
            implements DomainEvent {
        public String type() { return "provider.updated"; }
    }

    public record ProviderVerified(UUID eventId, Instant occurredAt, UUID providerId, UUID userId)
            implements DomainEvent {
        public String type() { return "provider.verified"; }
    }

    public record CategoryRequestResolved(UUID eventId, Instant occurredAt, UUID requestId, UUID providerId,
            String categoryId, String outcome) implements DomainEvent {
        public String type() { return "category.request.resolved"; }
    }

    public record RatingUpdated(UUID eventId, Instant occurredAt, UUID providerId, double ratingAvg, int ratingCount)
            implements DomainEvent {
        public String type() { return "rating.updated"; }
    }

    public record ReportCreated(UUID eventId, Instant occurredAt, UUID reportId, UUID providerId, String reason)
            implements DomainEvent {
        public String type() { return "report.created"; }
    }

    public record SubscriptionChanged(UUID eventId, Instant occurredAt, UUID providerId, String planId,
            String status, Instant periodEnd) implements DomainEvent {
        public String type() { return "subscription.changed"; }
    }
}
