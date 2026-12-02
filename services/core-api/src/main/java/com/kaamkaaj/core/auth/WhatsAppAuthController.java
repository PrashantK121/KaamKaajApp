package com.kaamkaaj.core.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reverse-OTP login over WhatsApp (docs/WHATSAPP_LOGIN.md).
 * TODO(feature/auth):
 *  - POST challenge: generate code, store in Redis with TTL kaamkaaj.auth.challenge-ttl-seconds, return wa.me link
 *  - Webhook (WhatsAppWebhookController): verify X-Hub-Signature-256, match code, mark VERIFIED with sender phone
 *  - GET challenge: return status + JWT when VERIFIED
 */
@RestController
@RequestMapping("/v1/auth/whatsapp")
public class WhatsAppAuthController {

    @PostMapping("/challenge")
    public ResponseEntity<Void> createChallenge() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/challenge/{challengeId}")
    public ResponseEntity<Void> challengeStatus(@PathVariable String challengeId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
