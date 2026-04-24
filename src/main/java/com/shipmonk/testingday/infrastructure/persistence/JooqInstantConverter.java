package com.shipmonk.testingday.infrastructure.persistence;

import jakarta.annotation.Nonnull;
import org.jooq.Converter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class JooqInstantConverter implements Converter<LocalDateTime, Instant> {

    @Override
    public Instant from(LocalDateTime databaseObject) {
        if (databaseObject == null)
            return null;
        return databaseObject.toInstant(ZoneOffset.UTC);
    }

    @Override
    public LocalDateTime to(Instant userObject) {
        if (userObject == null) {
            return null;
        }
        return LocalDateTime.ofInstant(userObject, ZoneOffset.UTC);
    }

    @Nonnull
    @Override
    public Class<LocalDateTime> fromType() {
        return LocalDateTime.class;
    }

    @Nonnull
    @Override
    public Class<Instant> toType() {
        return Instant.class;
    }
}
