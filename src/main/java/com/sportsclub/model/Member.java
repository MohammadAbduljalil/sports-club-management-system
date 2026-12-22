package com.sportsclub.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete superclass representing a regular club member.
 * Extended directly by {@link VipMember} to demonstrate concrete inheritance.
 */
public class Member extends Person {

    private final List<String> enrolledActivityIds = new ArrayList<>();

    public Member(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    public String getTier() {
        return "Regular";
    }

    public double getDiscountRate() {
        return 0.0;
    }

    public List<String> getEnrolledActivityIds() {
        return List.copyOf(enrolledActivityIds);
    }

    public int getEnrolledCount() {
        return enrolledActivityIds.size();
    }

    public boolean isEnrolledIn(String activityId) {
        return activityId != null && enrolledActivityIds.contains(activityId);
    }

    public boolean addEnrolledActivity(String activityId) {
        String cleanId = requireNonBlank(activityId, "Activity ID");
        if (enrolledActivityIds.contains(cleanId)) {
            return false;
        }
        return enrolledActivityIds.add(cleanId);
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
