package com.shipmonk.testingday.domain.exchangerates.fixer;

import java.time.LocalDate;

public interface FixerClient {
    FixerExchangeRatesResponse fetchRates(LocalDate date, String baseCurrency);
}
