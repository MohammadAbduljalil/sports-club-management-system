package com.sportsclub.exception;

/**
 * Thrown when a requested entity cannot be located in the system.
 */
public class EntityNotFoundException extends ClubException {

    private final String entityType;
    private final String identifier;

    public EntityNotFoundException(String entityType, String identifier) {
        super(entityType + " with ID '" + identifier + "' was not found.");
        this.entityType = entityType;
        this.identifier = identifier;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getIdentifier() {
        return identifier;
    }
}
