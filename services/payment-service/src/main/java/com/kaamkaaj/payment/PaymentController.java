package com.kaamkaaj.payment;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO(feature/subscriptions):
 *  - GET  /v1/plans                    active plans (public)
 *  - GET  /v1/subscriptions/me         current subscription + entitlements (provider)
 *  - POST /v1/subscriptions/checkout   create Razorpay subscription (UPI AutoPay) -> returns checkout params
 *  - POST /v1/webhooks/razorpay        verify X-Razorpay-Signature, idempotent via processed_webhook,
 *                                      update status, publish subscription.changed
 */
@RestController
public class PaymentController {

    @GetMapping("/v1/plans")
    public ResponseEntity<Void> plans() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/v1/subscriptions/me")
    public ResponseEntity<Void> mySubscription() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/v1/subscriptions/checkout")
    public ResponseEntity<Void> checkout() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/v1/webhooks/razorpay")
    public ResponseEntity<Void> razorpayWebhook() {
        return ResponseEntity.ok().build();
    }
}
