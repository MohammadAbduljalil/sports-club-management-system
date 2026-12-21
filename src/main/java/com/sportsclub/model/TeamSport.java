package com.sportsclub.model;

/**
 * Team-based sports activity (e.g., Football, Basketball).
 * Intentionally does not implement {@link Discountable}.
 */
public class TeamSport extends SportsActivity {

    public static final double REFEREE_FEE = 15.0;

    private int teamSize;
    private boolean refereeRequired;

    public TeamSport(String id, String name, double baseFee, int maxCapacity,
                     int teamSize, boolean refereeRequired) {
        super(id, name, baseFee, maxCapacity);
        if (teamSize < 2) {
            throw new IllegalArgumentException("Team size must be at least 2.");
        }
        this.teamSize = teamSize;
        this.refereeRequired = refereeRequired;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public boolean isRefereeRequired() {
        return refereeRequired;
    }

    @Override
    public double calculateSessionFee() {
        return round(getBaseFee() + (refereeRequired ? REFEREE_FEE : 0.0));
    }

    @Override
    public String getCategory() {
        return "Team Sport";
    }

    @Override
    public String getExtraDetails() {
        return "Team Size: " + teamSize + " per side | Referee Required: "
                + (refereeRequired ? "Yes (+$15.00)" : "No");
    }
}
