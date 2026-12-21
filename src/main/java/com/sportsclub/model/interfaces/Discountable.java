package com.sportsclub.model.interfaces;

import com.sportsclub.exception.InvalidInputException;

/**
 * Capability interface implemented by entities eligible for promotional or membership discounts.
 */
public interface Discountable {

    double getMaxDiscountPercent();

    double calculateDiscountedFee(double discountPercent) throws InvalidInputException;

    default boolean isDiscountEligible() {
        return getMaxDiscountPercent() > 0.0;
    }
}
