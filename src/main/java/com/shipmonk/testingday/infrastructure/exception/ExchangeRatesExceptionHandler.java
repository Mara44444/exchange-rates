package com.shipmonk.testingday.infrastructure.exception;

import com.shipmonk.testingday.api.ErrorMessageDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.util.UUID;

@RestControllerAdvice
public class ExchangeRatesExceptionHandler {

    private final Clock clock;

    public ExchangeRatesExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(ExchangeRatesServiceException.class)
    public ResponseEntity<ErrorMessageDto> handleExchangeRatesServiceException(
        ExchangeRatesServiceException exception
    ) {
        var responseStatus = exception.getResponseStatus() != null
            ? exception.getResponseStatus()
            : HttpStatus.INTERNAL_SERVER_ERROR;

        return ResponseEntity.status(responseStatus)
            .body(new ErrorMessageDto(
                //TODO random - beyond the scope
                UUID.randomUUID().toString(),
                clock.instant(),
                exception.getMessage(),
                exception.getErrorCode()
            ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessageDto> handleException(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorMessageDto(
                //TODO random - beyond the scope
                UUID.randomUUID().toString(),
                clock.instant(),
                exception.getMessage(),
                "unexpected_error"
            ));
    }
}
