package com.sportsclub.model.person;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Concrete subclass extending concrete superclass {@link Member} and implementing {@link Discountable}.
 */
public class VipMember extends Member implements Discountable {

    public static final double MIN_VIP_DISCOUNT = 5.0;
    public static final double MAX_VIP_DISCOUNT = 50.0;

    private double vipDiscountPercent;
    private int personalTrainerSessionsRemaining;
    private boolean loungeAccess;

    public VipMember(String id, String fullName, String email, String phone,
                     LocalDate dateJoined, double monthlyMembershipFee,
                     double vipDiscountPercent, int personalTrainerSessionsRemaining,
                     boolean loungeAccess) throws InvalidInputException {
        super(id, fullName, email, phone, dateJoined, monthlyMembershipFee);
        this.vipDiscountPercent = ValidationUtil.requireRange(
                vipDiscountPercent, MIN_VIP_DISCOUNT, MAX_VIP_DISCOUNT, "VIP Discount %"
        );
        this.personalTrainerSessionsRemaining = ValidationUtil.requireNonNegativeInt(
                personalTrainerSessionsRemaining, "Personal Trainer Sessions"
        );
        this.loungeAccess = loungeAccess;
    }

    public double getVipDiscountPercent() {
        return vipDiscountPercent;
    }

    public void setVipDiscountPercent(double vipDiscountPercent) throws InvalidInputException {
        this.vipDiscountPercent = ValidationUtil.requireRange(
                vipDiscountPercent, MIN_VIP_DISCOUNT, MAX_VIP_DISCOUNT, "VIP Discount %"
        );
    }

    public int getPersonalTrainerSessionsRemaining() {
        return personalTrainerSessionsRemaining;
    }

    public boolean hasLoungeAccess() {
        return loungeAccess;
    }

    public void setLoungeAccess(boolean loungeAccess) {
        this.loungeAccess = loungeAccess;
    }

    public void bookPersonalTrainerSession() throws ClubException {
        if (personalTrainerSessionsRemaining <= 0) {
            throw new ClubException("No personal trainer sessions remaining for VIP member '" + getFullName() + "'.");
        }
        personalTrainerSessionsRemaining--;
    }

    public void addPersonalTrainerSessions(int count) throws InvalidInputException {
        int validCount = ValidationUtil.requirePositiveInt(count, "Sessions to Add");
        personalTrainerSessionsRemaining += validCount;
    }

    @Override
    public double getMaxDiscountPercent() {
        return vipDiscountPercent;
    }

    @Override
    public double calculateDiscountedFee(double discountPercent) throws InvalidInputException {
        ValidationUtil.requireRange(discountPercent, 0.0, vipDiscountPercent, "Discount %");
        return ValidationUtil.roundMoney(getMonthlyMembershipFee() * (1.0 - discountPercent / 100.0));
    }

    @Override
    public String getMembershipTier() {
        return "VIP";
    }

    @Override
    public double getEffectiveDiscountPercent() {
        return vipDiscountPercent;
    }

    @Override
    public String getRole() {
        return "VIP Member";
    }

    @Override
    public String getSummary() {
        return super.getSummary() + String.format(
                Locale.ROOT,
                "%nPT Sessions Remaining: %d%nLounge Access: %s",
                personalTrainerSessionsRemaining, loungeAccess ? "Included" : "No"
        );
    }
}
