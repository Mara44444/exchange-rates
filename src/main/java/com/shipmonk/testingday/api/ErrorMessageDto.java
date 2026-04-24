package com.shipmonk.testingday.api;

import java.time.Instant;

public record ErrorMessageDto(
    String traceId,
    Instant timestamp,
    String message,
    String errorCode
) {
}
