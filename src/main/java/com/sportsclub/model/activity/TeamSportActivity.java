package com.sportsclub.model.activity;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.util.ValidationUtil;

import java.util.Locale;

/**
 * Represents a team-based sports activity such as Football, Basketball, or Volleyball.
 */
public class TeamSportActivity extends SportsActivity {

    public static final double REFEREE_SURCHARGE = 15.0;

    private int teamSize;
    private String fieldType;
    private boolean refereeRequired;

    public TeamSportActivity(String activityId, String name, String description,
                             double baseFee, int maxCapacity,
                             int teamSize, String fieldType, boolean refereeRequired)
            throws InvalidInputException {
        super(activityId, name, description, baseFee, maxCapacity);
        if (teamSize < 2) {
            throw new InvalidInputException("Team Size", "must be at least 2 players.");
        }
        this.teamSize = teamSize;
        this.fieldType = ValidationUtil.requireNonBlank(fieldType, "Field Type");
        this.refereeRequired = refereeRequired;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) throws InvalidInputException {
        if (teamSize < 2) {
            throw new InvalidInputException("Team Size", "must be at least 2 players.");
        }
        this.teamSize = teamSize;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) throws InvalidInputException {
        this.fieldType = ValidationUtil.requireNonBlank(fieldType, "Field Type");
    }

    public boolean isRefereeRequired() {
        return refereeRequired;
    }

    public void setRefereeRequired(boolean refereeRequired) {
        this.refereeRequired = refereeRequired;
    }

    @Override
    public double calculateSessionFee() {
        return ValidationUtil.roundMoney(getBaseFee() + (refereeRequired ? REFEREE_SURCHARGE : 0.0));
    }

    @Override
    public String getActivityCategory() {
        return "Team Sport";
    }

    @Override
    public String getSpecificDetails() {
        return String.format(
                Locale.ROOT,
                "Team Size: %d players per side%nField Type: %s%nReferee Required: %s",
                teamSize, fieldType, refereeRequired ? "Yes (+$" + String.format(Locale.ROOT, "%.2f", REFEREE_SURCHARGE) + ")" : "No"
        );
    }
}
