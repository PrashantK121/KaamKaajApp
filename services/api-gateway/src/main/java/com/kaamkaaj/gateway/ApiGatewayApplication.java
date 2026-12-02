package com.kaamkaaj.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single entry point for mobile + admin. Routes are configuration
 * (spring.cloud.gateway.server.webmvc.routes in config/&lt;env&gt;/api-gateway.yml), so adding or changing a route
 * is a restart, never a rebuild. Targets use lb://&lt;service&gt; → Spring Cloud LoadBalancer spreads calls
 * across the service's pods (discovered from Kubernetes on EKS).
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
