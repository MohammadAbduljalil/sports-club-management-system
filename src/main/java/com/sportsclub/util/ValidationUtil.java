package com.sportsclub.util;

import com.sportsclub.exception.InvalidInputException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Central validation and monetary rounding helper used across all domain classes.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_ALLOWED_PATTERN =
            Pattern.compile("^[+()\\-\\s0-9]+$");

    private ValidationUtil() {
    }

    public static String requireNonBlank(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "cannot be null or blank.");
        }
        return value.trim();
    }

    public static String requireValidEmail(String email, String fieldName) throws InvalidInputException {
        String trimmed = requireNonBlank(email, fieldName).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidInputException(fieldName, "must be a valid email address (e.g., name@example.com).");
        }
        return trimmed;
    }

    public static String requireValidPhone(String phone, String fieldName) throws InvalidInputException {
        String trimmed = requireNonBlank(phone, fieldName);
        if (!PHONE_ALLOWED_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidInputException(fieldName, "contains invalid characters.");
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            throw new InvalidInputException(fieldName, "must contain between 7 and 15 digits.");
        }
        return trimmed;
    }

    public static double requirePositive(double value, String fieldName) throws InvalidInputException {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            throw new InvalidInputException(fieldName, "must be a finite number greater than 0.");
        }
        return value;
    }

    public static double requireNonNegative(double value, String fieldName) throws InvalidInputException {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new InvalidInputException(fieldName, "must be a finite number greater than or equal to 0.");
        }
        return value;
    }

    public static int requirePositiveInt(int value, String fieldName) throws InvalidInputException {
        if (value <= 0) {
            throw new InvalidInputException(fieldName, "must be greater than 0.");
        }
        return value;
    }

    public static int requireNonNegativeInt(int value, String fieldName) throws InvalidInputException {
        if (value < 0) {
            throw new InvalidInputException(fieldName, "must be greater than or equal to 0.");
        }
        return value;
    }

    public static double requireRange(double value, double min, double max, String fieldName)
            throws InvalidInputException {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < min || value > max) {
            throw new InvalidInputException(
                    fieldName,
                    String.format(Locale.ROOT, "must be between %.2f and %.2f.", min, max)
            );
        }
        return value;
    }

    public static <T> T requireNonNull(T obj, String fieldName) throws InvalidInputException {
        if (obj == null) {
            throw new InvalidInputException(fieldName, "cannot be null.");
        }
        return obj;
    }

    public static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
