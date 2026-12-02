package com.kaamkaaj.provider;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO(feature/provider-profile):
 *  - POST   create/submit profile (manual or from ai-service voice onboarding); validate categories via CatalogClient
 *  - GET    public profile
 *  - PUT    /me/availability "available now" toggle (auto-expires per kaamkaaj.provider.availability)
 *  - publish provider.updated / provider.verified via EventPublisher
 */
@RestController
@RequestMapping("/v1/providers")
public class ProviderController {

    @PostMapping
    public ResponseEntity<Void> create() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{providerId}")
    public ResponseEntity<Void> get(@PathVariable UUID providerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/me/availability")
    public ResponseEntity<Void> setAvailability() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
