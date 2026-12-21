package com.sportsclub.exception;

/**
 * Thrown when a schedule overlaps with an existing coach, facility, or member booking.
 */
public class ScheduleConflictException extends ClubException {

    private final String conflictType;
    private final String details;

    public ScheduleConflictException(String conflictType, String details) {
        super("Schedule conflict (" + conflictType + "): " + details);
        this.conflictType = conflictType;
        this.details = details;
    }

    public String getConflictType() {
        return conflictType;
    }

    public String getDetails() {
        return details;
    }
}
