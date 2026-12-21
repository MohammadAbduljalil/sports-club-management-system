package com.sportsclub.model.person;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Concrete superclass representing a regular club member.
 * Extended directly by {@link VipMember} to demonstrate concrete inheritance.
 */
public class Member extends Person {

    public static final double DEFAULT_MONTHLY_FEE = 50.0;

    private boolean active;
    private double monthlyMembershipFee;
    private final Set<String> enrolledActivityIds;

    public Member(String id, String fullName, String email, String phone,
                  LocalDate dateJoined, double monthlyMembershipFee) throws InvalidInputException {
        super(id, fullName, email, phone, dateJoined);
        this.active = true;
        this.monthlyMembershipFee = ValidationUtil.roundMoney(
                ValidationUtil.requirePositive(monthlyMembershipFee, "Monthly Membership Fee")
        );
        this.enrolledActivityIds = new LinkedHashSet<>();
    }

    public Member(String id, String fullName, String email, String phone) throws InvalidInputException {
        this(id, fullName, email, phone, LocalDate.now(), DEFAULT_MONTHLY_FEE);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getMonthlyMembershipFee() {
        return monthlyMembershipFee;
    }

    public void setMonthlyMembershipFee(double monthlyMembershipFee) throws InvalidInputException {
        this.monthlyMembershipFee = ValidationUtil.roundMoney(
                ValidationUtil.requirePositive(monthlyMembershipFee, "Monthly Membership Fee")
        );
    }

    public Set<String> getEnrolledActivityIds() {
        return Collections.unmodifiableSet(enrolledActivityIds);
    }

    public int getEnrolledActivityCount() {
        return enrolledActivityIds.size();
    }

    public boolean isEnrolledIn(String activityId) {
        if (activityId == null) {
            return false;
        }
        return enrolledActivityIds.contains(activityId);
    }

    public boolean addEnrolledActivity(String activityId) throws InvalidInputException {
        String validId = ValidationUtil.requireNonBlank(activityId, "Activity ID");
        return enrolledActivityIds.add(validId);
    }

    public boolean removeEnrolledActivity(String activityId) {
        if (activityId == null) {
            return false;
        }
        return enrolledActivityIds.remove(activityId);
    }

    public String getMembershipTier() {
        return "Regular";
    }

    public double getEffectiveDiscountPercent() {
        return 0.0;
    }

    @Override
    public String getRole() {
        return "Regular Member";
    }

    @Override
    public String getSummary() {
        return String.format(
                Locale.ROOT,
                "ID: %s%nName: %s%nRole: %s%nEmail: %s%nPhone: %s%nJoined: %s%nStatus: %s%nMonthly Fee: $%.2f%nDiscount: %.1f%%%nEnrolled Activities: %d",
                getId(), getFullName(), getRole(), getEmail(), getPhone(),
                getDateJoined(), active ? "Active" : "Inactive",
                monthlyMembershipFee, getEffectiveDiscountPercent(), enrolledActivityIds.size()
        );
    }
}
