package com.shipmonk.testingday.domain.exchangerates;

import com.shipmonk.testingday.api.ExchangeRatesDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(
    path = "/api/v1/rates"
)
public class ExchangeRatesController {

    private final ExchangeRatesService exchangeRatesService;
    private final ExchangeRatesDtoMapper exchangeRatesDtoMapper;

    public ExchangeRatesController(
        ExchangeRatesService exchangeRatesService,
        ExchangeRatesDtoMapper exchangeRatesDtoMapper
    ) {
        this.exchangeRatesService = exchangeRatesService;
        this.exchangeRatesDtoMapper = exchangeRatesDtoMapper;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/{date}")
    public ResponseEntity<ExchangeRatesDto> getRates(
        @PathVariable
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date) {
        return ResponseEntity.ok(
            exchangeRatesDtoMapper.toDto(exchangeRatesService.getRates(date))
        );
    }
}
