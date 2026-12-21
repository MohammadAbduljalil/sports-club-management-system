package com.sportsclub.exception;

/**
 * Thrown when a requested entity ID cannot be found in the club.
 */
public class EntityNotFoundException extends ClubException {

    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " with ID '" + id + "' was not found.");
    }
}
