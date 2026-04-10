package com.hms.exception;

/**
 * Thrown when a patient or doctor lookup by ID returns no result.
 * Demonstrates: Custom unchecked exception for "not found" scenarios.
 */
public class RecordNotFoundException extends RuntimeException {

    private final String entityType;
    private final String entityId;

    public RecordNotFoundException(String entityType, String entityId) {
        super("%s not found with ID: %s".formatted(entityType, entityId));
        this.entityType = entityType;
        this.entityId = entityId;
    }

    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
}
