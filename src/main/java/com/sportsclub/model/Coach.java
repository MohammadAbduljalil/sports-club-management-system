package com.sportsclub.model;

import java.util.Locale;

/**
 * Represents a club coach extending {@link Person}.
 */
public class Coach extends Person {

    private String specialization;
    private double hourlyRate;

    public Coach(String id, String name, String email, String phone, String specialization, double hourlyRate) {
        super(id, name, email, phone);
        this.specialization = requireNonBlank(specialization, "Specialization");
        setHourlyRate(hourlyRate);
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = requireNonBlank(specialization, "Specialization");
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        if (Double.isNaN(hourlyRate) || Double.isInfinite(hourlyRate) || hourlyRate <= 0.0) {
            throw new IllegalArgumentException("Hourly rate must be greater than 0.");
        }
        this.hourlyRate = Math.round(hourlyRate * 100.0) / 100.0; // Only 2 decimal places
    }

    @Override
    public String getRole() {
        return "Coach";
    }

    @Override
    public String getDetails() {
        return String.format(Locale.ROOT,
                "ID: %s | %s (Coach)%nEmail: %s | Phone: %s%nSpecialization: %s | Hourly Rate: $%.2f",
                getId(), getName(), getEmail(), getPhone(), specialization, hourlyRate);
    }
}
