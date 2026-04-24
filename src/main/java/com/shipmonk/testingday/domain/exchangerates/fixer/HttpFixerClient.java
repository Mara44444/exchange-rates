package com.shipmonk.testingday.domain.exchangerates.fixer;

import com.shipmonk.testingday.config.FixerProperties;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;

import static org.springframework.util.Assert.notNull;

public class HttpFixerClient implements FixerClient {
    private final RestClient restClient;
    private final FixerProperties properties;

    public HttpFixerClient(RestClient restClient, FixerProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public FixerExchangeRatesResponse fetchRates(LocalDate date, String baseCurrency) {
        notNull(date, "date cannot be null");
        notNull(baseCurrency, "base currency cannot be null");
        var url = UriComponentsBuilder.fromUriString(properties.baseUrl())
            .pathSegment(date.toString())
            .queryParam("base", baseCurrency)
            .queryParam("access_key", properties.accessKey())
            .toUriString();

        try {
            return restClient.get()
                .uri(url)
                .retrieve()
                .body(FixerExchangeRatesResponse.class);
        } catch (RestClientResponseException exception) {
            // TODO better handling and logging beyond the scope
            throw new FixerClientException(
                "Fixer returned non-success response",
                exception
            );
        } catch (RestClientException exception) {
            throw new FixerClientException("Fixer request failed", exception);
        }
    }
}
