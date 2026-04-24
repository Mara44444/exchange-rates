package com.shipmonk.testingday.domain.exchangerates;

import com.github.f4b6a3.uuid.UuidCreator;
import com.shipmonk.testingday.config.ExchangeRatesProperties;
import com.shipmonk.testingday.domain.exchangerates.fixer.FixerClient;
import com.shipmonk.testingday.domain.exchangerates.model.CurrencyRate;
import com.shipmonk.testingday.domain.exchangerates.model.ExchangeRatesSnapshot;
import com.shipmonk.testingday.domain.exchangerates.persistence.ExchangeRatesRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

@Service
public class ExchangeRatesService {
    private final ExchangeRatesRepository repository;
    private final ExchangeRatesProperties exchangeRatesProperties;
    private final FixerClient fixerClient;
    private final Clock clock;

    public ExchangeRatesService(
        ExchangeRatesRepository repository,
        ExchangeRatesProperties exchangeRatesProperties,
        FixerClient fixerClient, Clock clock
    ) {
        this.repository = repository;
        this.exchangeRatesProperties = exchangeRatesProperties;
        this.fixerClient = fixerClient;
        this.clock = clock;
    }

    public ExchangeRatesSnapshot getRates(LocalDate date) {
        var exchangeRatesSnapshot = repository.findByDate(date, exchangeRatesProperties.baseCurrency());
        if (exchangeRatesSnapshot == null) {
            var now = clock.instant();
            var response = fixerClient.fetchRates(date, exchangeRatesProperties.baseCurrency());
            exchangeRatesSnapshot = new ExchangeRatesSnapshot(
                UuidCreator.getTimeOrderedEpoch(),
                response.date(),
                response.base(),
                response.externalTimestamp(),
                now,
                validUntil(date, now),
                response.rates().entrySet().stream()
                    .map(entry -> new CurrencyRate(entry.getKey(), entry.getValue()))
                    .toList()
            );
            repository.save(exchangeRatesSnapshot);
        }
        return exchangeRatesSnapshot;
    }

    private Instant validUntil(LocalDate date, Instant now) {
        var today = LocalDate.now(clock);
        if (!date.equals(today)) {
            return null;
        }
        return now.plus(exchangeRatesProperties.todayCacheTtl());
    }
}
