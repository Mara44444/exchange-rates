package com.shipmonk.testingday.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ExchangeRatesProperties.class)
public class ExchangeRatesConfig {
}
