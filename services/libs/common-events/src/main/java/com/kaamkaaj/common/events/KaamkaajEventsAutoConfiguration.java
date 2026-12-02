package com.kaamkaaj.common.events;

import io.awspring.cloud.sns.core.SnsTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(afterName = "io.awspring.cloud.autoconfigure.sns.SnsAutoConfiguration")
@EnableConfigurationProperties(KaamkaajEventsProperties.class)
public class KaamkaajEventsAutoConfiguration {

    @Bean
    @ConditionalOnBean(SnsTemplate.class)
    @ConditionalOnProperty(prefix = "kaamkaaj.events", name = "topic")
    EventPublisher eventPublisher(SnsTemplate sns, KaamkaajEventsProperties props) {
        return new EventPublisher(sns, props.topic());
    }
}
