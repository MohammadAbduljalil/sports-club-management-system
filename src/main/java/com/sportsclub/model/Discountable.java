package com.sportsclub.model;

/**
 * Interface for activities that support promotional discounts.
 */
public interface Discountable {

    double getMaxDiscount();

    double calculateDiscountedFee(double discountPercent);
}
