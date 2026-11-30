package com.vivascruz.nexotracker.common.exception;

/**
 * A single validation error, exposed in the {@code errors} property of a validation problem.
 *
 * @param field   name of the invalid field or parameter
 * @param message human-readable reason
 */
public record FieldErrorDetail(String field, String message) {}
