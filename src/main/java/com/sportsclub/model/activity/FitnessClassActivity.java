package com.sportsclub.model.activity;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.util.ValidationUtil;

import java.util.Locale;

/**
 * Represents a group fitness class such as Yoga, HIIT, or Pilates.
 */
public class FitnessClassActivity extends SportsActivity implements Discountable {

    public static final double EXTENDED_DURATION_SURCHARGE = 10.0;

    private String studioRoom;
    private String intensityLevel;
    private int durationMinutes;
    private double maxDiscountPercent;

    public FitnessClassActivity(String activityId, String name, String description,
                                double baseFee, int maxCapacity,
                                String studioRoom, String intensityLevel,
                                int durationMinutes, double maxDiscountPercent)
            throws InvalidInputException {
        super(activityId, name, description, baseFee, maxCapacity);
        this.studioRoom = ValidationUtil.requireNonBlank(studioRoom, "Studio Room");
        this.intensityLevel = validateIntensity(intensityLevel);
        this.durationMinutes = (int) ValidationUtil.requireRange(durationMinutes, 15, 180, "Duration (minutes)");
        this.maxDiscountPercent = ValidationUtil.requireRange(maxDiscountPercent, 0.0, 50.0, "Max Discount %");
    }

    public String getStudioRoom() {
        return studioRoom;
    }

    public void setStudioRoom(String studioRoom) throws InvalidInputException {
        this.studioRoom = ValidationUtil.requireNonBlank(studioRoom, "Studio Room");
    }

    public String getIntensityLevel() {
        return intensityLevel;
    }

    public void setIntensityLevel(String intensityLevel) throws InvalidInputException {
        this.intensityLevel = validateIntensity(intensityLevel);
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) throws InvalidInputException {
        this.durationMinutes = (int) ValidationUtil.requireRange(durationMinutes, 15, 180, "Duration (minutes)");
    }

    @Override
    public double getMaxDiscountPercent() {
        return maxDiscountPercent;
    }

    public void setMaxDiscountPercent(double maxDiscountPercent) throws InvalidInputException {
        this.maxDiscountPercent = ValidationUtil.requireRange(maxDiscountPercent, 0.0, 50.0, "Max Discount %");
    }

    @Override
    public double calculateDiscountedFee(double discountPercent) throws InvalidInputException {
        ValidationUtil.requireRange(discountPercent, 0.0, maxDiscountPercent, "Discount %");
        return ValidationUtil.roundMoney(calculateSessionFee() * (1.0 - discountPercent / 100.0));
    }

    @Override
    public double calculateSessionFee() {
        return ValidationUtil.roundMoney(getBaseFee() + (durationMinutes > 60 ? EXTENDED_DURATION_SURCHARGE : 0.0));
    }

    @Override
    public String getActivityCategory() {
        return "Fitness Class";
    }

    @Override
    public String getSpecificDetails() {
        return String.format(
                Locale.ROOT,
                "Studio Room: %s%nIntensity Level: %s%nDuration: %d min%s%nMax Discount: %.1f%%",
                studioRoom, intensityLevel, durationMinutes,
                durationMinutes > 60 ? String.format(Locale.ROOT, " (Extended +$%.2f)", EXTENDED_DURATION_SURCHARGE) : "",
                maxDiscountPercent
        );
    }

    private static String validateIntensity(String level) throws InvalidInputException {
        String trimmed = ValidationUtil.requireNonBlank(level, "Intensity Level");
        if (trimmed.equalsIgnoreCase("Low")) {
            return "Low";
        }
        if (trimmed.equalsIgnoreCase("Medium")) {
            return "Medium";
        }
        if (trimmed.equalsIgnoreCase("High")) {
            return "High";
        }
        throw new InvalidInputException("Intensity Level", "must be Low, Medium, or High.");
    }
}
