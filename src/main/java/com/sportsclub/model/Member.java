package com.sportsclub.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Concrete superclass representing a regular club member.
 * Extended directly by {@link VipMember} to demonstrate concrete inheritance.
 */
public class Member extends Person {

    private final Set<String> enrolledActivityIds = new LinkedHashSet<>();

    public Member(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    public String getTier() {
        return "Regular";
    }

    public double getDiscountRate() {
        return 0.0;
    }

    public Set<String> getEnrolledActivityIds() {
        return Collections.unmodifiableSet(enrolledActivityIds);
    }

    public int getEnrolledCount() {
        return enrolledActivityIds.size();
    }

    public boolean isEnrolledIn(String activityId) {
        return activityId != null && enrolledActivityIds.contains(activityId);
    }

    public boolean addEnrolledActivity(String activityId) {
        return enrolledActivityIds.add(requireNonBlank(activityId, "Activity ID"));
    }

    public boolean removeEnrolledActivity(String activityId) {
        return activityId != null && enrolledActivityIds.remove(activityId);
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public String getDetails() {
        return String.format("ID: %s | %s (%s)%nEmail: %s | Phone: %s%nDiscount: %.0f%% | Enrolled Activities: %d",
                getId(), getName(), getTier(), getEmail(), getPhone(), getDiscountRate(), getEnrolledCount());
    }
}
