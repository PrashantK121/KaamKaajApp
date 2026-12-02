package com.kaamkaaj.search;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO(feature/geo-search): ST_DWithin on provider_index within min(radiusKm, provider radius),
 * filter by category / availableNow, hide stale providers, order by RankingScorer. Contact details are
 * fetched from provider-service for the returned page only.
 */
@RestController
public class SearchController {

    @GetMapping("/v1/search/providers")
    public ResponseEntity<Void> search(@RequestParam double lat, @RequestParam double lng,
            @RequestParam(required = false) String categoryId, @RequestParam(required = false) String q,
            @RequestParam(required = false) Double radiusKm, @RequestParam(defaultValue = "false") boolean availableNow) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
