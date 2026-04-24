package com.shipmonk.testingday.integrationtest.exchangerates;

import com.shipmonk.testingday.api.ErrorMessageDto;
import com.shipmonk.testingday.api.ExchangeRatesDto;
import com.shipmonk.testingday.domain.exchangerates.model.CurrencyRate;
import com.shipmonk.testingday.domain.exchangerates.model.ExchangeRatesSnapshot;
import com.shipmonk.testingday.domain.exchangerates.persistence.ExchangeRatesRepository;
import com.shipmonk.testingday.integrationtest.config.ShipmonkIntegrationTest;
import org.jooq.DSLContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.boot.resttestclient.TestRestTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.shipmonk.testingday.jooq.tables.ExchangeRate.EXCHANGE_RATE;
import static com.shipmonk.testingday.jooq.tables.ExchangeRateSnapshot.EXCHANGE_RATE_SNAPSHOT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;

@ShipmonkIntegrationTest
public class ExchangeRatesIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-04-23T10:00:00Z");

    @Autowired
    private MockRestServiceServer mockRestServiceServer;

    @Autowired
    private ExchangeRatesRepository exchangeRatesRepository;

    @Autowired
    private DSLContext dsl;

    @MockitoBean
    private Clock clock;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void cleanDb() {
        dsl.deleteFrom(EXCHANGE_RATE).execute();
        dsl.deleteFrom(EXCHANGE_RATE_SNAPSHOT).execute();
        mockRestServiceServer.reset();
        Mockito.when(clock.instant()).thenReturn(NOW);
        Mockito.when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    @Test
    void shouldFetchRatesFromFixerAndPersistThemWhenDatabaseIsEmpty() {
        var date = LocalDate.now(clock);
        var externalTimestamp = clock.instant().minusSeconds(60);

        mockRestServiceServer.expect(once(),
                requestTo(fixerUrl(date)))
            .andExpect(method(GET))
            .andRespond(withSuccess(fixerResponse(date, externalTimestamp), MediaType.APPLICATION_JSON));

        var response = getRates(date);

        mockRestServiceServer.verify();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(new ExchangeRatesDto(
            date,
            "USD",
            Map.of(
                "EUR", new BigDecimal("0.8800"),
                "CZK", new BigDecimal("25.1000")
            )
        ));

        var snapshot = exchangeRatesRepository.findByDate(date, "USD");
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.rateDate()).isEqualTo(date);
        assertThat(snapshot.baseCurrency()).isEqualTo("USD");
        assertThat(snapshot.rates())
            .hasSize(2)
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("EUR");
                assertThat(rate.rate()).hasToString("0.8800000000");
            })
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("CZK");
                assertThat(rate.rate()).hasToString("25.1000000000");
            });
    }

    @Test
    void shouldRefreshRatesWhenCachedSnapshotIsStale() {
        var date = LocalDate.now(clock);
        var now = clock.instant();
        var externalTimestamp = now.minusSeconds(60);
        exchangeRatesRepository.save(new ExchangeRatesSnapshot(
            UUID.randomUUID(),
            date,
            "USD",
            now.minusSeconds(7200),
            now.minusSeconds(7200),
            now.minusSeconds(1),
            List.of(
                new CurrencyRate("EUR", new BigDecimal("0.77")),
                new CurrencyRate("CZK", new BigDecimal("24.00"))
            )
        ));

        mockRestServiceServer.expect(once(),
                requestTo(fixerUrl(date)))
            .andExpect(method(GET))
            .andRespond(withSuccess(fixerResponse(date, externalTimestamp), MediaType.APPLICATION_JSON));

        var response = getRates(date);

        mockRestServiceServer.verify();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(new ExchangeRatesDto(
            date,
            "USD",
            Map.of(
                "EUR", new BigDecimal("0.8800"),
                "CZK", new BigDecimal("25.1000")
            )
        ));

        var snapshot = exchangeRatesRepository.findByDate(date, "USD");
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.rates())
            .hasSize(2)
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("EUR");
                assertThat(rate.rate()).hasToString("0.8800000000");
            })
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("CZK");
                assertThat(rate.rate()).hasToString("25.1000000000");
            });
    }

    @Test
    void shouldUseCachedRatesWhenValidUntilIsNull() {
        var date = LocalDate.now(clock).minusDays(1);
        var now = clock.instant();
        exchangeRatesRepository.save(new ExchangeRatesSnapshot(
            UUID.randomUUID(),
            date,
            "USD",
            now.minusSeconds(7200),
            now.minusSeconds(7200),
            null,
            List.of(
                new CurrencyRate("EUR", new BigDecimal("0.77")),
                new CurrencyRate("CZK", new BigDecimal("24.00"))
            )
        ));

        var response = getRates(date);

        mockRestServiceServer.verify();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(new ExchangeRatesDto(
            date,
            "USD",
            Map.of(
                "EUR", new BigDecimal("0.7700"),
                "CZK", new BigDecimal("24.0000")
            )
        ));

        var snapshot = exchangeRatesRepository.findByDate(date, "USD");
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.validUntil()).isNull();
        assertThat(snapshot.rates())
            .hasSize(2)
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("EUR");
                assertThat(rate.rate()).hasToString("0.7700000000");
            })
            .anySatisfy(rate -> {
                assertThat(rate.currency()).isEqualTo("CZK");
                assertThat(rate.rate()).hasToString("24.0000000000");
            });
    }

    @Test
    void shouldReturnErrorMessageDtoWhenFixerReturnsNonOkResponse() {
        var date = LocalDate.now(clock);

        mockRestServiceServer.expect(once(), requestTo(fixerUrl(date)))
            .andExpect(method(GET))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                    {
                      "success": false
                    }
                    """));

        var response = getError(date);

        mockRestServiceServer.verify();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEqualTo(new ErrorMessageDto(
            response.getBody().traceId(),
            clock.instant(),
            "Fixer returned non-success response",
            "fixer_client_error"
        ));
        assertThat(response.getBody().traceId()).isNotBlank();
        assertThat(exchangeRatesRepository.findByDate(date, "USD")).isNull();
    }

    private ResponseEntity<ExchangeRatesDto> getRates(LocalDate date) {
        return restTemplate.getForEntity("/api/v1/rates/{date}", ExchangeRatesDto.class, date);
    }

    private ResponseEntity<ErrorMessageDto> getError(LocalDate date) {
        return restTemplate.getForEntity("/api/v1/rates/{date}", ErrorMessageDto.class, date);
    }

    private String fixerUrl(LocalDate date) {
        return "http://fixer.test/api/" + date + "?base=USD&access_key=test-access-key";
    }

    private String fixerResponse(LocalDate date, Instant externalTimestamp) {
        return """
            {
              "success": true,
              "date": "%s",
              "timestamp": %s,
              "base": "USD",
              "rates": {
                "EUR": 0.88,
                "CZK": 25.10
              }
            }
            """.formatted(date, externalTimestamp.getEpochSecond());
    }
}
