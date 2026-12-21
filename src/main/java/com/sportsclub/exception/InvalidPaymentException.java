package com.sportsclub.exception;

/**
 * Thrown when a payment fails validation, processing, or refund rules.
 */
public class InvalidPaymentException extends ClubException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
