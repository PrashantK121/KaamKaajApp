package com.kaamkaaj.provider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** provider-service: Provider profiles, business hours, rate card, availability, verification, freshness. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ProviderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProviderServiceApplication.class, args);
    }
}
