package com.vivascruz.nexotracker.common.exception;

/** The request is syntactically valid but its parameters are not acceptable. Translated to {@code 400}. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
