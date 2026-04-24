package com.shipmonk.testingday.infrastructure.exception;

import org.springframework.http.HttpStatus;

public abstract class ExchangeRatesServiceException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus responseStatus;

    protected ExchangeRatesServiceException(String errorCode, String message, Throwable cause) {
        this(errorCode, message, cause, null);
    }

    protected ExchangeRatesServiceException(
        String errorCode,
        String message,
        Throwable cause,
        HttpStatus responseStatus
    ) {
        super(message, cause);
        this.errorCode = errorCode;
        this.responseStatus = responseStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getResponseStatus() {
        return responseStatus;
    }
}
