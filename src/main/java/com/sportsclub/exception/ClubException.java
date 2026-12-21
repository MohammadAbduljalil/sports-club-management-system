package com.sportsclub.exception;

/**
 * Base checked exception for all domain-level errors in the Sports Club Management System.
 */
public class ClubException extends Exception {

    public ClubException(String message) {
        super(message);
    }

    public ClubException(String message, Throwable cause) {
        super(message, cause);
    }
}
