package com.shipmonk.testingday.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.exchange-rates")
public record ExchangeRatesProperties(
    String baseCurrency,
    Duration todayCacheTtl
) {
}
