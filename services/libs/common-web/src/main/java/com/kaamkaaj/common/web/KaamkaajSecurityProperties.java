package com.kaamkaaj.common.web;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * kaamkaaj.security.* — shared by every service (set per env in config/&lt;env&gt;/&lt;service&gt;.yml).
 *
 * @param jwtEnabled  validate JWTs issued by auth-service (JWKS at spring.security.oauth2.resourceserver.jwt.jwk-set-uri)
 * @param publicPaths Ant-style paths that never need a token (health, login, webhooks, public reads)
 */
@ConfigurationProperties(prefix = "kaamkaaj.security")
public record KaamkaajSecurityProperties(
        @DefaultValue("false") boolean jwtEnabled,
        @DefaultValue({"/actuator/health/**", "/actuator/info"}) List<String> publicPaths) {}
