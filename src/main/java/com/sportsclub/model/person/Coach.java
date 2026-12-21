package com.sportsclub.model.person;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Represents a club coach extending {@link Person} and implementing {@link Certifiable}.
 */
public class Coach extends Person implements Certifiable {

    private String specialization;
    private int yearsOfExperience;
    private double hourlyRate;
    private String certificationId;
    private LocalDate certificationExpiry;

    public Coach(String id, String fullName, String email, String phone, LocalDate dateJoined,
                 String specialization, int yearsOfExperience, double hourlyRate,
                 String certificationId, LocalDate certificationExpiry) throws InvalidInputException {
        super(id, fullName, email, phone, dateJoined);
        this.specialization = ValidationUtil.requireNonBlank(specialization, "Specialization");
        this.yearsOfExperience = ValidationUtil.requireNonNegativeInt(yearsOfExperience, "Years of Experience");
        this.hourlyRate = ValidationUtil.roundMoney(ValidationUtil.requirePositive(hourlyRate, "Hourly Rate"));
        this.certificationId = ValidationUtil.requireNonBlank(certificationId, "Certification ID");
        this.certificationExpiry = ValidationUtil.requireNonNull(certificationExpiry, "Certification Expiry");
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) throws InvalidInputException {
        this.specialization = ValidationUtil.requireNonBlank(specialization, "Specialization");
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) throws InvalidInputException {
        this.yearsOfExperience = ValidationUtil.requireNonNegativeInt(yearsOfExperience, "Years of Experience");
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) throws InvalidInputException {
        this.hourlyRate = ValidationUtil.roundMoney(ValidationUtil.requirePositive(hourlyRate, "Hourly Rate"));
    }

    @Override
    public String getCertificationId() {
        return certificationId;
    }

    public void setCertificationId(String certificationId) throws InvalidInputException {
        this.certificationId = ValidationUtil.requireNonBlank(certificationId, "Certification ID");
    }

    @Override
    public LocalDate getCertificationExpiry() {
        return certificationExpiry;
    }

    public void setCertificationExpiry(LocalDate certificationExpiry) throws InvalidInputException {
        this.certificationExpiry = ValidationUtil.requireNonNull(certificationExpiry, "Certification Expiry");
    }

    @Override
    public String getSafetyRequirements() {
        return "Valid coaching license, First Aid & CPR certification for " + specialization + ".";
    }

    @Override
    public String getRole() {
        return "Coach";
    }

    @Override
    public String getSummary() {
        return String.format(
                Locale.ROOT,
                "ID: %s%nName: %s%nRole: %s%nEmail: %s%nPhone: %s%nJoined: %s%nSpecialization: %s%nExperience: %d yrs%nHourly Rate: $%.2f%nCertification: %s (Expires %s - %s)%nSafety Requirements: %s",
                getId(), getFullName(), getRole(), getEmail(), getPhone(), getDateJoined(),
                specialization, yearsOfExperience, hourlyRate,
                certificationId, certificationExpiry,
                isCertificationValid() ? "VALID" : "EXPIRED",
                getSafetyRequirements()
        );
    }
}
