package com.sportsclub.exception;

/**
 * Thrown when a member is already enrolled in the specified activity or schedule.
 */
public class AlreadyEnrolledException extends ClubException {

    private final String memberId;
    private final String targetName;

    public AlreadyEnrolledException(String memberId, String targetName) {
        super("Member '" + memberId + "' is already enrolled in '" + targetName + "'.");
        this.memberId = memberId;
        this.targetName = targetName;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getTargetName() {
        return targetName;
    }
}
