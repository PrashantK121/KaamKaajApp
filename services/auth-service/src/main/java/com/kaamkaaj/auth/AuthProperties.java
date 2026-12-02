package com.kaamkaaj.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** kaamkaaj.auth.* (docs/WHATSAPP_LOGIN.md). Secrets (WhatsApp token, JWT signing key) come from env vars. */
@ConfigurationProperties(prefix = "kaamkaaj.auth")
public record AuthProperties(
        @DefaultValue("300") int challengeTtlSeconds,
        @DefaultValue("false") boolean templateOtpEnabled,
        @DefaultValue("KAAMKAAJ LOGIN") String loginKeyword,
        String whatsappBusinessNumber) {}
