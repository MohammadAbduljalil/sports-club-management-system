package com.sportsclub.exception;

/**
 * Thrown when a schedule overlaps with an existing coach or facility booking.
 */
public class ScheduleConflictException extends ClubException {

    public ScheduleConflictException(String message) {
        super(message);
    }
}
