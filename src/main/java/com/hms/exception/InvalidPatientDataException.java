package com.hms.exception;

/**
 * Thrown when patient data fails validation (e.g., blank name, negative age).
 * Demonstrates: Custom checked exception with detailed field-level error message.
 */
public class InvalidPatientDataException extends Exception {

    private final String field;

    public InvalidPatientDataException(String field, String message) {
        super("Invalid patient data [%s]: %s".formatted(field, message));
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
