package com.sportsclub.exception;

/**
 * Thrown when attempting to register an entity whose unique identifier or email already exists.
 */
public class DuplicateEntityException extends ClubException {

    private final String entityType;
    private final String identifier;

    public DuplicateEntityException(String entityType, String identifier) {
        super(entityType + " with identifier '" + identifier + "' already exists.");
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
