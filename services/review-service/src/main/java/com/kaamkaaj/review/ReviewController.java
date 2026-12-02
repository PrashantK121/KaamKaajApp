package com.kaamkaaj.review;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO(feature/ratings): persist contact events, enforce RatingEligibility, recompute aggregates and
 * publish rating.updated; reports publish report.created (support alert).
 */
@RestController
public class ReviewController {

    @PostMapping("/v1/providers/{providerId}/contact-events")
    public ResponseEntity<Void> logContact(@PathVariable UUID providerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/v1/providers/{providerId}/ratings")
    public ResponseEntity<Void> rate(@PathVariable UUID providerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/v1/providers/{providerId}/ratings")
    public ResponseEntity<Void> list(@PathVariable UUID providerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/v1/reports")
    public ResponseEntity<Void> report() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
