package com.sportsclub.model.payment;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Member;
import com.sportsclub.util.ValidationUtil;

import java.util.regex.Pattern;

/**
 * Payment settled via an online gateway or digital wallet.
 */
public class OnlinePayment extends Payment {

    private static final Pattern REFERENCE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{5,}$");

    private final String gatewayProvider;
    private final String transactionReference;
    private final String accountIdentifier;

    public OnlinePayment(String paymentId, Member member, SportsActivity activity,
                         double grossAmount, double discountPercent, String description,
                         String gatewayProvider, String transactionReference, String accountIdentifier)
            throws InvalidInputException, InvalidPaymentException {
        super(paymentId, member, activity, grossAmount, discountPercent, description);
        this.gatewayProvider = ValidationUtil.requireNonBlank(gatewayProvider, "Gateway Provider");
        this.transactionReference = validateReference(transactionReference);
        this.accountIdentifier = ValidationUtil.requireNonBlank(accountIdentifier, "Account Identifier");
    }

    public String getGatewayProvider() {
        return gatewayProvider;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public String getAccountIdentifier() {
        return accountIdentifier;
    }

    @Override
    protected void validateAndExecutePayment() throws InvalidPaymentException {
        if (transactionReference == null || !REFERENCE_PATTERN.matcher(transactionReference).matches()) {
            throw new InvalidPaymentException("Online transaction reference is invalid.");
        }
    }

    @Override
    public String getPaymentMethod() {
        return "Online";
    }

    @Override
    public String getMethodDetails() {
        return gatewayProvider + " Ref: " + transactionReference + " (" + accountIdentifier + ")";
    }

    private static String validateReference(String reference) throws InvalidPaymentException {
        if (reference == null || reference.trim().isEmpty()) {
            throw new InvalidPaymentException("Transaction reference cannot be blank.");
        }
        String trimmed = reference.trim();
        if (!REFERENCE_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidPaymentException(
                    "Transaction reference must be at least 5 characters (letters, digits, '-' or '_')."
            );
        }
        return trimmed;
    }
}
