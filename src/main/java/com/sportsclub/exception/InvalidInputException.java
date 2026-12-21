package com.sportsclub.exception;

/**
 * Thrown when user or caller input fails validation rules.
 */
public class InvalidInputException extends ClubException {

    private final String fieldName;

    public InvalidInputException(String fieldName, String message) {
        super(fieldName + ": " + message);
        this.fieldName = fieldName;
    }

    public InvalidInputException(String message) {
        super(message);
        this.fieldName = null;
    }

    public String getFieldName() {
        return fieldName;
    }
}
