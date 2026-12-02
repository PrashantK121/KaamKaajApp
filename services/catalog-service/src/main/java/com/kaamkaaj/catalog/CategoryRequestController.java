package com.kaamkaaj.catalog;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Category request flow (docs/PRD.md §5.1): unknown category during onboarding -> PENDING request ->
 * support creates or maps a category in the admin panel -> publish category.request.resolved
 * (provider-service completes the profile, notification-service tells the provider on WhatsApp).
 * TODO(feature/category-requests): persistence + EventPublisher.
 */
@RestController
public class CategoryRequestController {

    @PostMapping("/v1/category-requests")
    public ResponseEntity<Void> create() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/v1/admin/category-requests")
    public ResponseEntity<Void> pendingQueue() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/v1/admin/category-requests/{requestId}/resolve")
    public ResponseEntity<Void> resolve(@PathVariable UUID requestId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
