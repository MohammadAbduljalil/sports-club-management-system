package com.sportsclub.exception;

/**
 * Thrown when attempting to enroll a member into a full sports activity or schedule.
 */
public class ActivityFullException extends ClubException {

    private final String activityName;
    private final int maxCapacity;

    public ActivityFullException(String activityName, int maxCapacity) {
        super("'" + activityName + "' has reached its maximum capacity of " + maxCapacity + ".");
        this.activityName = activityName;
        this.maxCapacity = maxCapacity;
    }

    public String getActivityName() {
        return activityName;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}
