package com.vivascruz.nexotracker.common.exception;

import org.springframework.http.HttpStatus;

/**
 * An external API (the Riot Games API) failed or is unavailable. Translated to the given status,
 * usually {@code 502 Bad Gateway} or {@code 503 Service Unavailable}.
 */
public class ExternalServiceException extends RuntimeException {

    private final HttpStatus status;

    public ExternalServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public ExternalServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
