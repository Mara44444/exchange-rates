package com.shipmonk.testingday.domain.exchangerates.fixer;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

public record FixerExchangeRatesResponse(
    boolean success,
    LocalDate date,
    @JsonProperty("timestamp")
    Instant externalTimestamp,
    String base,
    Map<String, BigDecimal> rates
) {
}
