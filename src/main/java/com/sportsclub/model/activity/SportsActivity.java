package com.sportsclub.model.activity;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.AlreadyEnrolledException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.util.ValidationUtil;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract superclass representing a sports activity offered by the club.
 * Implements {@link Comparable} so activities can be sorted using {@link com.sportsclub.util.GenericSorter}.
 */
public abstract class SportsActivity implements Comparable<SportsActivity> {

    private final String activityId;
    private String name;
    private String description;
    private double baseFee;
    private int maxCapacity;
    private final Set<String> enrolledMemberIds;

    protected SportsActivity(String activityId, String name, String description,
                             double baseFee, int maxCapacity) throws InvalidInputException {
        this.activityId = ValidationUtil.requireNonBlank(activityId, "Activity ID");
        this.name = ValidationUtil.requireNonBlank(name, "Activity Name");
        this.description = ValidationUtil.requireNonBlank(description, "Description");
        this.baseFee = ValidationUtil.roundMoney(ValidationUtil.requirePositive(baseFee, "Base Fee"));
        this.maxCapacity = ValidationUtil.requirePositiveInt(maxCapacity, "Max Capacity");
        this.enrolledMemberIds = new LinkedHashSet<>();
    }

    public String getActivityId() {
        return activityId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidInputException {
        this.name = ValidationUtil.requireNonBlank(name, "Activity Name");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) throws InvalidInputException {
        this.description = ValidationUtil.requireNonBlank(description, "Description");
    }

    public double getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(double baseFee) throws InvalidInputException {
        this.baseFee = ValidationUtil.roundMoney(ValidationUtil.requirePositive(baseFee, "Base Fee"));
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) throws InvalidInputException {
        int validCapacity = ValidationUtil.requirePositiveInt(maxCapacity, "Max Capacity");
        if (validCapacity < enrolledMemberIds.size()) {
            throw new InvalidInputException(
                    "Max Capacity",
                    "cannot be less than the current enrolled count (" + enrolledMemberIds.size() + ")."
            );
        }
        this.maxCapacity = validCapacity;
    }

    public void enrollMember(String memberId)
            throws InvalidInputException, AlreadyEnrolledException, ActivityFullException {
        String validId = ValidationUtil.requireNonBlank(memberId, "Member ID");
        if (enrolledMemberIds.contains(validId)) {
            throw new AlreadyEnrolledException(validId, name);
        }
        if (isFull()) {
            throw new ActivityFullException(name, maxCapacity);
        }
        enrolledMemberIds.add(validId);
    }

    public boolean unenrollMember(String memberId) {
        if (memberId == null) {
            return false;
        }
        return enrolledMemberIds.remove(memberId);
    }

    public boolean isMemberEnrolled(String memberId) {
        if (memberId == null) {
            return false;
        }
        return enrolledMemberIds.contains(memberId);
    }

    public Set<String> getEnrolledMemberIds() {
        return Collections.unmodifiableSet(enrolledMemberIds);
    }

    public int getEnrolledCount() {
        return enrolledMemberIds.size();
    }

    public int getAvailableSpots() {
        return Math.max(0, maxCapacity - enrolledMemberIds.size());
    }

    public boolean isFull() {
        return enrolledMemberIds.size() >= maxCapacity;
    }

    public abstract double calculateSessionFee();

    public abstract String getActivityCategory();

    public abstract String getSpecificDetails();

    /**
     * Template method combining shared activity details with subclass-specific polymorphic details.
     */
    public String getActivityDetails() {
        return String.format(
                Locale.ROOT,
                "ID: %s%nName: %s%nCategory: %s%nDescription: %s%nBase Fee: $%.2f%nTotal Session Fee: $%.2f%nCapacity: %d / %d (%d spots available)%n%s",
                activityId, name, getActivityCategory(), description,
                baseFee, calculateSessionFee(),
                enrolledMemberIds.size(), maxCapacity, getAvailableSpots(),
                getSpecificDetails()
        );
    }

    @Override
    public int compareTo(SportsActivity other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare SportsActivity to null.");
        }
        int feeCmp = Double.compare(this.calculateSessionFee(), other.calculateSessionFee());
        if (feeCmp != 0) {
            return feeCmp;
        }
        int nameCmp = this.name.compareToIgnoreCase(other.name);
        if (nameCmp != 0) {
            return nameCmp;
        }
        return this.activityId.compareTo(other.activityId);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SportsActivity other)) {
            return false;
        }
        return Objects.equals(this.activityId, other.activityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(activityId);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s - %s ($%.2f)", name, getActivityCategory(), calculateSessionFee());
    }
}
