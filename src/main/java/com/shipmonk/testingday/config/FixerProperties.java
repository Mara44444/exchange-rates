package com.shipmonk.testingday.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "fixer")
public record FixerProperties(
    String baseUrl,
    String accessKey,
    Duration readTimeout,
    Duration connectionTimeout
) {
}
