package com.sportsclub.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Abstract superclass representing any person in the sports club (members and coaches).
 */
public abstract class Person {

    private final String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        this.id = requireNonBlank(id, "ID");
        this.name = requireNonBlank(name, "Name");
        this.email = validateEmail(email);
        this.phone = requireNonBlank(phone, "Phone");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNonBlank(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = requireNonBlank(phone, "Phone");
    }

    public abstract String getRole();

    public abstract String getDetails();

    protected static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    private static String validateEmail(String email) {
        String clean = requireNonBlank(email, "Email").toLowerCase(Locale.ROOT);
        if (!clean.contains("@") || !clean.contains(".") || clean.startsWith("@") || clean.endsWith(".")) {
            throw new IllegalArgumentException("Email must be a valid address (e.g., name@club.edu).");
        }
        return clean;
    }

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
        return name + " (" + id + " - " + getRole() + ")";
    }
}
