package com.shipmonk.testingday.domain.exchangerates.fixer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

public class DummyFixerClient implements FixerClient {
    @Override
    public FixerExchangeRatesResponse fetchRates(LocalDate date, String baseCurrency) {
        return new FixerExchangeRatesResponse(
            true,
            date,
            Instant.now(),
            baseCurrency,
            Map.of(
                "EUR", BigDecimal.ONE,
                "USD", new BigDecimal("1.08"),
                "GBP", new BigDecimal("0.86")
            )
        );
    }
}
