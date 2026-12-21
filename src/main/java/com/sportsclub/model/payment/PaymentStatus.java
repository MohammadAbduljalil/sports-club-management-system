package com.sportsclub.model.payment;

/**
 * Lifecycle status of a club payment transaction.
 */
public enum PaymentStatus {
    PENDING,
    COMPLETED,
    REFUNDED,
    FAILED
}
