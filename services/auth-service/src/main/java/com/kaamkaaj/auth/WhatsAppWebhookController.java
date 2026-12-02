package com.kaamkaaj.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * WhatsApp Cloud API webhook (routed by the gateway: /v1/webhooks/whatsapp).
 * TODO(feature/auth):
 *  - GET: Meta verification handshake (hub.mode / hub.verify_token / hub.challenge)
 *  - POST: verify X-Hub-Signature-256, LoginMessageParser.extractCode -> mark challenge VERIFIED (sender = phone),
 *    publish user.registered for new users; reply "Login ho gaya" inside the free service window
 */
@RestController
@RequestMapping("/v1/webhooks/whatsapp")
public class WhatsAppWebhookController {

    @GetMapping
    public ResponseEntity<String> verify() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    public ResponseEntity<Void> receive() {
        return ResponseEntity.ok().build();
    }
}
