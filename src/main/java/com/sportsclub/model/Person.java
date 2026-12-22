package com.sportsclub.model;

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
        String clean = requireNonBlank(email, "Email").toLowerCase();
        int at = clean.indexOf('@');
        if (at <= 0 || clean.indexOf('.', at) <= at + 1 || clean.endsWith(".")) {
            throw new IllegalArgumentException("Email must be a valid address (e.g., name@club.edu).");
        }
        return clean;
    }

    @Override
    public String toString() {
        return name + " (" + id + " - " + getRole() + ")";
    }
}
