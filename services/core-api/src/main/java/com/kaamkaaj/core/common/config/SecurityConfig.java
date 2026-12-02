package com.kaamkaaj.core.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Skeleton security: stateless, public read endpoints open.
 * TODO(feature/auth): JWT resource server issued after WhatsApp reverse-OTP; roles CONSUMER / PROVIDER / ADMIN.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/v1/auth/**", "/v1/webhooks/**").permitAll()
                        .requestMatchers("/v1/categories/**", "/v1/search/**", "/v1/plans/**").permitAll()
                        // TODO: tighten once JWT is in place
                        .anyRequest().permitAll());
        return http.build();
    }
}
