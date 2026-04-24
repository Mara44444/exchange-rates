package com.shipmonk.testingday.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JooqInstantConverterTest {
    private final JooqInstantConverter converter = new JooqInstantConverter();

    @Test
    void shouldConvertLocalDateTimeToInstant() {
        var databaseValue = LocalDateTime.of(2026, 4, 24, 10, 15, 30);

        var result = converter.from(databaseValue);

        assertEquals(Instant.parse("2026-04-24T10:15:30Z"), result);
    }

    @Test
    void shouldConvertInstantToLocalDateTime() {
        var userValue = Instant.parse("2026-04-24T10:15:30Z");

        var result = converter.to(userValue);

        assertEquals(LocalDateTime.of(2026, 4, 24, 10, 15, 30), result);
    }

    @Test
    void shouldReturnNullForNullValues() {
        assertNull(converter.from(null));
        assertNull(converter.to(null));
    }
}
