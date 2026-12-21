package com.sportsclub.model;

/**
 * Group fitness class activity (e.g., Yoga, HIIT) implementing {@link Discountable}.
 */
public class FitnessClass extends SportsActivity implements Discountable {

    public static final double EXTENDED_SURCHARGE = 10.0;

    private String studio;
    private int durationMinutes;
    private double maxDiscount;

    public FitnessClass(String id, String name, double baseFee, int maxCapacity,
                        String studio, int durationMinutes, double maxDiscount) {
        super(id, name, baseFee, maxCapacity);
        if (studio == null || studio.trim().isEmpty()) {
            throw new IllegalArgumentException("Studio cannot be blank.");
        }
        if (durationMinutes < 15 || durationMinutes > 180) {
            throw new IllegalArgumentException("Duration must be between 15 and 180 minutes.");
        }
        if (Double.isNaN(maxDiscount) || maxDiscount < 0.0 || maxDiscount > 50.0) {
            throw new IllegalArgumentException("Max discount must be between 0% and 50%.");
        }
        this.studio = studio.trim();
        this.durationMinutes = durationMinutes;
        this.maxDiscount = maxDiscount;
    }

    public String getStudio() {
        return studio;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public double getMaxDiscount() {
        return maxDiscount;
    }

    @Override
    public double calculateDiscountedFee(double discountPercent) {
        if (Double.isNaN(discountPercent) || discountPercent < 0.0 || discountPercent > maxDiscount) {
            throw new IllegalArgumentException("Discount must be between 0% and " + maxDiscount + "%.");
        }
        return round(calculateSessionFee() * (1.0 - discountPercent / 100.0));
    }

    @Override
    public double calculateSessionFee() {
        return round(getBaseFee() + (durationMinutes > 60 ? EXTENDED_SURCHARGE : 0.0));
    }

    @Override
    public String getCategory() {
        return "Fitness Class";
    }

    @Override
    public String getExtraDetails() {
        return "Studio: " + studio + " | Duration: " + durationMinutes + " min"
                + (durationMinutes > 60 ? " (+$10.00 extended)" : "")
                + " | Max Discount: " + maxDiscount + "%";
    }
}
