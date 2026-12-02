package com.kaamkaaj.common.events;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * kaamkaaj.events.* — topic/queue names are config (they differ per env: kaamkaaj-dev-provider-events …).
 *
 * @param enabled turn off to run a service without AWS/LocalStack (unit tests, quick local runs)
 * @param topic   SNS topic this service publishes to (null for pure consumers)
 * @param queue   SQS queue this service consumes from (null for pure producers)
 */
@ConfigurationProperties(prefix = "kaamkaaj.events")
public record KaamkaajEventsProperties(@DefaultValue("true") boolean enabled, String topic, String queue) {}
