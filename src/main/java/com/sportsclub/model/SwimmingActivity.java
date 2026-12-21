package com.sportsclub.model;

/**
 * Swimming activity implementing {@link Discountable}.
 */
public class SwimmingActivity extends SportsActivity implements Discountable {

    public static final double HEATED_POOL_FEE = 12.0;

    private double poolDepthMeters;
    private boolean heatedPool;
    private double maxDiscount;

    public SwimmingActivity(String id, String name, double baseFee, int maxCapacity,
                            double poolDepthMeters, boolean heatedPool, double maxDiscount) {
        super(id, name, baseFee, maxCapacity);
        if (Double.isNaN(poolDepthMeters) || poolDepthMeters < 0.5 || poolDepthMeters > 10.0) {
            throw new IllegalArgumentException("Pool depth must be between 0.5 and 10.0 meters.");
        }
        if (Double.isNaN(maxDiscount) || maxDiscount < 0.0 || maxDiscount > 40.0) {
            throw new IllegalArgumentException("Max discount must be between 0% and 40%.");
        }
        this.poolDepthMeters = poolDepthMeters;
        this.heatedPool = heatedPool;
        this.maxDiscount = maxDiscount;
    }

    public double getPoolDepthMeters() {
        return poolDepthMeters;
    }

    public boolean isHeatedPool() {
        return heatedPool;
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
        return round(getBaseFee() + (heatedPool ? HEATED_POOL_FEE : 0.0));
    }

    @Override
    public String getCategory() {
        return "Swimming";
    }

    @Override
    public String getExtraDetails() {
        return "Pool Depth: " + poolDepthMeters + "m | Heated Pool: "
                + (heatedPool ? "Yes (+$12.00)" : "No")
                + " | Max Discount: " + maxDiscount + "%";
    }
}
