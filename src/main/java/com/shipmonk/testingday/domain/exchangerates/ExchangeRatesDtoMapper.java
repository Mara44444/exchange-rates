package com.shipmonk.testingday.domain.exchangerates;

import com.shipmonk.testingday.api.ExchangeRatesDto;
import com.shipmonk.testingday.domain.exchangerates.model.CurrencyRate;
import com.shipmonk.testingday.domain.exchangerates.model.ExchangeRatesSnapshot;
import org.mapstruct.Mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Mapper
public interface ExchangeRatesDtoMapper {

    ExchangeRatesDto toDto(ExchangeRatesSnapshot exchangeRatesSnapshot);

    default Map<String, BigDecimal> map(List<CurrencyRate> rates) {
        return rates.stream()
            .collect(java.util.stream.Collectors.toMap(
                CurrencyRate::currency,
                rate -> normalize(rate.rate())
            ));
    }

    default BigDecimal normalize(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }
}
