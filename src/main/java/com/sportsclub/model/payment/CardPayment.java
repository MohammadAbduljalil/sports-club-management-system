package com.sportsclub.model.payment;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Member;
import com.sportsclub.util.ValidationUtil;

import java.util.regex.Pattern;

/**
 * Payment settled via credit/debit card.
 * Stores only the masked card number for encapsulation and security.
 */
public class CardPayment extends Payment {

    private static final Pattern SIXTEEN_DIGITS = Pattern.compile("^\\d{16}$");

    private final String cardHolderName;
    private final String cardBrand;
    private final String maskedCardNumber;

    public CardPayment(String paymentId, Member member, SportsActivity activity,
                       double grossAmount, double discountPercent, String description,
                       String cardHolderName, String cardBrand, String rawCardNumber)
            throws InvalidInputException, InvalidPaymentException {
        super(paymentId, member, activity, grossAmount, discountPercent, description);
        this.cardHolderName = ValidationUtil.requireNonBlank(cardHolderName, "Card Holder Name");
        this.cardBrand = ValidationUtil.requireNonBlank(cardBrand, "Card Brand");
        this.maskedCardNumber = maskAndValidateCardNumber(rawCardNumber);
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public String getCardBrand() {
        return cardBrand;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    @Override
    protected void validateAndExecutePayment() throws InvalidPaymentException {
        if (maskedCardNumber == null || !maskedCardNumber.startsWith("****-****-****-")) {
            throw new InvalidPaymentException("Card details are invalid or corrupted.");
        }
    }

    @Override
    public String getPaymentMethod() {
        return "Card";
    }

    @Override
    public String getMethodDetails() {
        return cardBrand + " " + maskedCardNumber + " (" + cardHolderName + ")";
    }

    private static String maskAndValidateCardNumber(String rawCardNumber) throws InvalidPaymentException {
        if (rawCardNumber == null) {
            throw new InvalidPaymentException("Card number cannot be null.");
        }
        String digitsOnly = rawCardNumber.replaceAll("[\\s-]+", "");
        if (!SIXTEEN_DIGITS.matcher(digitsOnly).matches()) {
            throw new InvalidPaymentException(
                    "Card number must contain exactly 16 digits (spaces or hyphens allowed)."
            );
        }
        return "****-****-****-" + digitsOnly.substring(12);
    }
}
