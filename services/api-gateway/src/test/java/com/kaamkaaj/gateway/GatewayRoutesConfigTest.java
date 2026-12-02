package com.kaamkaaj.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

/** Guards the default route table: every backend service is reachable and uses lb:// load balancing. */
class GatewayRoutesConfigTest {

    @Test
    void everyServiceHasALoadBalancedRoute() throws Exception {
        List<PropertySource<?>> sources =
                new YamlPropertySourceLoader().load("app", new ClassPathResource("application.yml"));
        Map<?, ?> props = (Map<?, ?>) sources.getFirst().getSource();

        List<String> uris = props.entrySet().stream()
                .filter(e -> e.getKey().toString().matches("spring\\.cloud\\.gateway\\.server\\.webmvc\\.routes\\[\\d+]\\.uri"))
                .map(e -> e.getValue().toString())
                .toList();

        assertThat(uris).allMatch(u -> u.startsWith("lb://"));
        assertThat(uris).contains(
                "lb://auth-service", "lb://provider-service", "lb://catalog-service", "lb://search-service",
                "lb://review-service", "lb://payment-service", "lb://ai-service");
    }
}
