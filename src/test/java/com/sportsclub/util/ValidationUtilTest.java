package com.sportsclub.util;

import com.sportsclub.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilTest {

    @Test
    @DisplayName("requireNonBlank trims valid strings and rejects null/blank")
    void testRequireNonBlank() throws InvalidInputException {
        assertEquals("Sports Club", ValidationUtil.requireNonBlank("  Sports Club  ", "Name"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonBlank(null, "Name"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonBlank("   ", "Name"));
    }

    @Test
    @DisplayName("requireValidEmail normalizes lowercase and rejects malformed addresses")
    void testRequireValidEmail() throws InvalidInputException {
        assertEquals("user.name@club.edu", ValidationUtil.requireValidEmail("  User.Name@Club.EDU ", "Email"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidEmail("not-an-email", "Email"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidEmail("a@b", "Email"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidEmail("@example.com", "Email"));
    }

    @Test
    @DisplayName("requireValidPhone validates characters and digit count (7-15)")
    void testRequireValidPhone() throws InvalidInputException {
        assertEquals("+20 (100) 555-0101", ValidationUtil.requireValidPhone("  +20 (100) 555-0101  ", "Phone"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidPhone("12345", "Phone"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidPhone("1234567890123456", "Phone"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireValidPhone("0100-ABC-1234", "Phone"));
    }

    @Test
    @DisplayName("requirePositive and requireNonNegative reject NaN, Infinity, and invalid signs")
    void testNumericSignChecks() throws InvalidInputException {
        assertEquals(12.5, ValidationUtil.requirePositive(12.5, "Fee"));
        assertEquals(0.0, ValidationUtil.requireNonNegative(0.0, "Discount"));

        assertThrows(InvalidInputException.class, () -> ValidationUtil.requirePositive(0.0, "Fee"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requirePositive(-1.0, "Fee"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requirePositive(Double.NaN, "Fee"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requirePositive(Double.POSITIVE_INFINITY, "Fee"));

        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonNegative(-0.01, "Discount"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonNegative(Double.NEGATIVE_INFINITY, "Discount"));
    }

    @Test
    @DisplayName("Integer checks enforce positive and non-negative constraints")
    void testIntegerChecks() throws InvalidInputException {
        assertEquals(1, ValidationUtil.requirePositiveInt(1, "Capacity"));
        assertEquals(0, ValidationUtil.requireNonNegativeInt(0, "Experience"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requirePositiveInt(0, "Capacity"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonNegativeInt(-1, "Experience"));
    }

    @Test
    @DisplayName("requireRange checks inclusive bounds and rejects NaN/Infinite")
    void testRequireRange() throws InvalidInputException {
        assertEquals(0.0, ValidationUtil.requireRange(0.0, 0.0, 50.0, "Discount"));
        assertEquals(50.0, ValidationUtil.requireRange(50.0, 0.0, 50.0, "Discount"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireRange(-0.1, 0.0, 50.0, "Discount"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireRange(50.1, 0.0, 50.0, "Discount"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireRange(Double.NaN, 0.0, 50.0, "Discount"));
    }

    @Test
    @DisplayName("requireNonNull and roundMoney behave accurately")
    void testNonNullAndRoundMoney() throws InvalidInputException {
        assertEquals("ok", ValidationUtil.requireNonNull("ok", "Obj"));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.requireNonNull(null, "Obj"));
        assertEquals(19.99, ValidationUtil.roundMoney(19.986));
        assertEquals(10.12, ValidationUtil.roundMoney(10.124));
    }
}
