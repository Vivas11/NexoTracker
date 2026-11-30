package com.vivascruz.nexotracker.common.exception;

/** The requested resource does not exist. Translated to {@code 404 Not Found}. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
