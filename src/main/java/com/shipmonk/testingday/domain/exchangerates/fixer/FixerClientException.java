package com.shipmonk.testingday.domain.exchangerates.fixer;

import com.shipmonk.testingday.infrastructure.exception.ExchangeRatesServiceException;

public class FixerClientException extends ExchangeRatesServiceException {

    private static final String ERROR_CODE = "fixer_client_error";

    public FixerClientException(String message, Throwable cause) {
        super(ERROR_CODE, message, cause);
    }
}
