package com.kaamkaaj.common.web;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Applied to every service that depends on common-web.
 * Each service validates JWTs itself (defence in depth) — the gateway is not the only check.
 */
@AutoConfiguration
@EnableConfigurationProperties(KaamkaajSecurityProperties.class)
public class KaamkaajWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain kaamkaajSecurityFilterChain(HttpSecurity http, KaamkaajSecurityProperties props)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (props.jwtEnabled()) {
            http.authorizeHttpRequests(auth -> auth
                            .requestMatchers(props.publicPaths().toArray(String[]::new)).permitAll()
                            .anyRequest().authenticated())
                    .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()));
        } else {
            // Skeleton mode until auth-service issues JWTs (TODO(feature/auth)).
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        }
        return http.build();
    }

    @Bean
    @ConditionalOnMissingBean
    CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }
}
