package com.shipmonk.testingday.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record ExchangeRatesDto(
    LocalDate rateDate,
    String baseCurrency,
    Map<String, BigDecimal> rates
) {
}
