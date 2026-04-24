package com.shipmonk.testingday.domain.exchangerates.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ExchangeRatesSnapshot(
    UUID id,
    LocalDate rateDate,
    String baseCurrency,
    Instant externalTimestamp,
    Instant createdAt,
    Instant validUntil,
    List<CurrencyRate> rates
) {
}
