package com.sportsclub.model.person;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Abstract superclass representing any person associated with the sports club.
 */
public abstract class Person {

    private final String id;
    private String fullName;
    private String email;
    private String phone;
    private final LocalDate dateJoined;

    protected Person(String id, String fullName, String email, String phone, LocalDate dateJoined)
            throws InvalidInputException {
        this.id = ValidationUtil.requireNonBlank(id, "ID");
        this.fullName = ValidationUtil.requireNonBlank(fullName, "Full Name");
        this.email = ValidationUtil.requireValidEmail(email, "Email");
        this.phone = ValidationUtil.requireValidPhone(phone, "Phone");
        this.dateJoined = ValidationUtil.requireNonNull(dateJoined, "Date Joined");
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidInputException {
        this.fullName = ValidationUtil.requireNonBlank(fullName, "Full Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidInputException {
        this.email = ValidationUtil.requireValidEmail(email, "Email");
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) throws InvalidInputException {
        this.phone = ValidationUtil.requireValidPhone(phone, "Phone");
    }

    public LocalDate getDateJoined() {
        return dateJoined;
    }

    public abstract String getRole();

    public abstract String getSummary();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Person other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return fullName + " (" + id + " - " + getRole() + ")";
    }
}
