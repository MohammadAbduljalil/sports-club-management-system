package com.sportsclub.model.activity;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Represents an aquatic sports activity requiring safety certification and supporting discounts.
 */
public class AquaticActivity extends SportsActivity implements Certifiable, Discountable {

    public static final double SAFETY_SURCHARGE = 8.0;
    public static final double HEATED_POOL_SURCHARGE = 12.0;

    private double poolDepthMeters;
    private boolean heatedPool;
    private String lifeguardCertId;
    private LocalDate lifeguardCertExpiry;
    private double maxDiscountPercent;

    public AquaticActivity(String activityId, String name, String description,
                           double baseFee, int maxCapacity,
                           double poolDepthMeters, boolean heatedPool,
                           String lifeguardCertId, LocalDate lifeguardCertExpiry,
                           double maxDiscountPercent) throws InvalidInputException {
        super(activityId, name, description, baseFee, maxCapacity);
        this.poolDepthMeters = ValidationUtil.requireRange(poolDepthMeters, 0.5, 10.0, "Pool Depth (m)");
        this.heatedPool = heatedPool;
        this.lifeguardCertId = ValidationUtil.requireNonBlank(lifeguardCertId, "Lifeguard Certification ID");
        this.lifeguardCertExpiry = ValidationUtil.requireNonNull(lifeguardCertExpiry, "Lifeguard Certification Expiry");
        this.maxDiscountPercent = ValidationUtil.requireRange(maxDiscountPercent, 0.0, 40.0, "Max Discount %");
    }

    public double getPoolDepthMeters() {
        return poolDepthMeters;
    }

    public void setPoolDepthMeters(double poolDepthMeters) throws InvalidInputException {
        this.poolDepthMeters = ValidationUtil.requireRange(poolDepthMeters, 0.5, 10.0, "Pool Depth (m)");
    }

    public boolean isHeatedPool() {
        return heatedPool;
    }

    public void setHeatedPool(boolean heatedPool) {
        this.heatedPool = heatedPool;
    }

    @Override
    public String getCertificationId() {
        return lifeguardCertId;
    }

    public void setLifeguardCertId(String lifeguardCertId) throws InvalidInputException {
        this.lifeguardCertId = ValidationUtil.requireNonBlank(lifeguardCertId, "Lifeguard Certification ID");
    }

    @Override
    public LocalDate getCertificationExpiry() {
        return lifeguardCertExpiry;
    }

    public void setLifeguardCertExpiry(LocalDate lifeguardCertExpiry) throws InvalidInputException {
        this.lifeguardCertExpiry = ValidationUtil.requireNonNull(lifeguardCertExpiry, "Lifeguard Certification Expiry");
    }

    @Override
    public String getSafetyRequirements() {
        return "Certified lifeguard on duty, rescue equipment ready, pool depth "
                + String.format(Locale.ROOT, "%.1fm", poolDepthMeters) + ".";
    }

    @Override
    public double getMaxDiscountPercent() {
        return maxDiscountPercent;
    }

    public void setMaxDiscountPercent(double maxDiscountPercent) throws InvalidInputException {
        this.maxDiscountPercent = ValidationUtil.requireRange(maxDiscountPercent, 0.0, 40.0, "Max Discount %");
    }

    @Override
    public double calculateDiscountedFee(double discountPercent) throws InvalidInputException {
        ValidationUtil.requireRange(discountPercent, 0.0, maxDiscountPercent, "Discount %");
        return ValidationUtil.roundMoney(calculateSessionFee() * (1.0 - discountPercent / 100.0));
    }

    @Override
    public double calculateSessionFee() {
        double surcharge = SAFETY_SURCHARGE + (heatedPool ? HEATED_POOL_SURCHARGE : 0.0);
        return ValidationUtil.roundMoney(getBaseFee() + surcharge);
    }

    @Override
    public String getActivityCategory() {
        return "Aquatic";
    }

    @Override
    public String getSpecificDetails() {
        return String.format(
                Locale.ROOT,
                "Pool Depth: %.1f m%nHeated Pool: %s%nLifeguard Safety Surcharge: $%.2f%nCertification: %s (Expires %s - %s)%nMax Discount: %.1f%%",
                poolDepthMeters,
                heatedPool ? String.format(Locale.ROOT, "Yes (+$%.2f)", HEATED_POOL_SURCHARGE) : "No",
                SAFETY_SURCHARGE,
                lifeguardCertId, lifeguardCertExpiry,
                isCertificationValid() ? "VALID" : "EXPIRED",
                maxDiscountPercent
        );
    }
}
