package com.sportsclub.model;

/**
 * Concrete subclass extending concrete superclass {@link Member} with a VIP discount rate.
 */
public class VipMember extends Member {

    private double discountRate;

    public VipMember(String id, String name, String email, String phone, double discountRate) {
        super(id, name, email, phone);
        setDiscountRate(discountRate);
    }

    @Override
    public double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(double discountRate) {
        if (Double.isNaN(discountRate) || discountRate < 5.0 || discountRate > 50.0) {
            throw new IllegalArgumentException("VIP discount rate must be between 5% and 50%.");
        }
        this.discountRate = discountRate;
    }

    @Override
    public String getTier() {
        return "VIP";
    }

    @Override
    public String getRole() {
        return "VIP Member";
    }

    @Override
    public String getDetails() {
        return super.getDetails() + "\nVIP Benefits: Priority booking & " + discountRate + "% discount";
    }
}
