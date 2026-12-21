package com.sportsclub.exception;

/**
 * Thrown when attempting to enroll a member in an activity that has reached capacity.
 */
public class ActivityFullException extends ClubException {

    public ActivityFullException(String activityName, int maxCapacity) {
        super("'" + activityName + "' is full (max capacity: " + maxCapacity + ").");
    }
}
