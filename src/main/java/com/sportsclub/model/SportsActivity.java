package com.sportsclub.model;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.ClubException;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract superclass representing a sports activity offered by the club.
 * Implements {@link Comparable} so activities can be sorted using {@link com.sportsclub.service.GenericSorter}.
 */
public abstract class SportsActivity implements Comparable<SportsActivity> {

    private final String id;
    private String name;
    private double baseFee;
    private int maxCapacity;
    private final Set<String> enrolledMemberIds = new LinkedHashSet<>();

    protected SportsActivity(String id, String name, double baseFee, int maxCapacity) {
        this.id = requireNonBlank(id, "Activity ID");
        this.name = requireNonBlank(name, "Activity Name");
        setBaseFee(baseFee);
        setMaxCapacity(maxCapacity);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNonBlank(name, "Activity Name");
    }

    public double getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(double baseFee) {
        if (Double.isNaN(baseFee) || Double.isInfinite(baseFee) || baseFee <= 0.0) {
            throw new IllegalArgumentException("Base fee must be greater than 0.");
        }
        this.baseFee = round(baseFee);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be greater than 0.");
        }
        if (maxCapacity < enrolledMemberIds.size()) {
            throw new IllegalArgumentException("Max capacity cannot be less than enrolled count (" + enrolledMemberIds.size() + ").");
        }
        this.maxCapacity = maxCapacity;
    }

    public void enrollMember(String memberId) throws ClubException {
        String cleanId = requireNonBlank(memberId, "Member ID");
        if (enrolledMemberIds.contains(cleanId)) {
            throw new ClubException("Member '" + cleanId + "' is already enrolled in '" + name + "'.");
        }
        if (isFull()) {
            throw new ActivityFullException(name, maxCapacity);
        }
        enrolledMemberIds.add(cleanId);
    }

    public boolean unenrollMember(String memberId) {
        return memberId != null && enrolledMemberIds.remove(memberId);
    }

    public boolean isMemberEnrolled(String memberId) {
        return memberId != null && enrolledMemberIds.contains(memberId);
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

    public abstract String getCategory();

    public abstract String getExtraDetails();

    public String getDetails() {
        return String.format(Locale.ROOT,
                "ID: %s%nName: %s%nCategory: %s%nBase Fee: $%.2f%nSession Fee: $%.2f%nCapacity: %d / %d (%d spots left)%n%s",
                id, name, getCategory(), baseFee, calculateSessionFee(),
                enrolledMemberIds.size(), maxCapacity, getAvailableSpots(), getExtraDetails());
    }

    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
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
        return this.id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SportsActivity other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s - $%.2f)", name, getCategory(), calculateSessionFee());
    }
}
