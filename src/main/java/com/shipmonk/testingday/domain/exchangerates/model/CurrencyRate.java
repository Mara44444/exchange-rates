package com.shipmonk.testingday.domain.exchangerates.model;

import java.math.BigDecimal;

public record CurrencyRate(
    String currency,
    BigDecimal rate
) {
}
