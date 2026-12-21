package com.sportsclub.model.activity;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.util.ValidationUtil;

import java.util.Locale;

/**
 * Represents an individual sports activity such as Tennis, Squash, or Archery.
 */
public class IndividualSportActivity extends SportsActivity {

    private SkillLevel skillLevel;
    private boolean equipmentProvided;
    private double equipmentRentalFee;

    public IndividualSportActivity(String activityId, String name, String description,
                                   double baseFee, int maxCapacity,
                                   SkillLevel skillLevel, boolean equipmentProvided,
                                   double equipmentRentalFee) throws InvalidInputException {
        super(activityId, name, description, baseFee, maxCapacity);
        this.skillLevel = ValidationUtil.requireNonNull(skillLevel, "Skill Level");
        this.equipmentProvided = equipmentProvided;
        this.equipmentRentalFee = equipmentProvided
                ? ValidationUtil.roundMoney(ValidationUtil.requireNonNegative(equipmentRentalFee, "Equipment Rental Fee"))
                : 0.0;
    }

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) throws InvalidInputException {
        this.skillLevel = ValidationUtil.requireNonNull(skillLevel, "Skill Level");
    }

    public boolean isEquipmentProvided() {
        return equipmentProvided;
    }

    public void setEquipmentProvided(boolean equipmentProvided) {
        this.equipmentProvided = equipmentProvided;
        if (!equipmentProvided) {
            this.equipmentRentalFee = 0.0;
        }
    }

    public double getEquipmentRentalFee() {
        return equipmentRentalFee;
    }

    public void setEquipmentRentalFee(double equipmentRentalFee) throws InvalidInputException {
        double validFee = ValidationUtil.roundMoney(
                ValidationUtil.requireNonNegative(equipmentRentalFee, "Equipment Rental Fee")
        );
        this.equipmentRentalFee = equipmentProvided ? validFee : 0.0;
    }

    @Override
    public double calculateSessionFee() {
        return ValidationUtil.roundMoney(getBaseFee() + (equipmentProvided ? equipmentRentalFee : 0.0));
    }

    @Override
    public String getActivityCategory() {
        return "Individual Sport";
    }

    @Override
    public String getSpecificDetails() {
        return String.format(
                Locale.ROOT,
                "Skill Level: %s%nEquipment Provided: %s",
                skillLevel.getDisplayName(),
                equipmentProvided
                        ? String.format(Locale.ROOT, "Yes (Rental Fee: $%.2f)", equipmentRentalFee)
                        : "No (Bring your own)"
        );
    }
}
