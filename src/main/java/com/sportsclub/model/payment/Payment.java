package com.sportsclub.model.payment;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.interfaces.Payable;
import com.sportsclub.model.person.Member;
import com.sportsclub.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Abstract superclass representing a payment transaction.
 * Uses the Template Method pattern in {@link #processPayment()} and implements {@link Payable}.
 */
public abstract class Payment implements Payable {

    private static final DateTimeFormatter RECEIPT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String paymentId;
    private final Member member;
    private final SportsActivity activity;
    private final double grossAmount;
    private final double discountPercent;
    private final LocalDateTime timestamp;
    private PaymentStatus status;
    private final String description;

    protected Payment(String paymentId, Member member, SportsActivity activity,
                      double grossAmount, double discountPercent, String description)
            throws InvalidInputException {
        this.paymentId = ValidationUtil.requireNonBlank(paymentId, "Payment ID");
        this.member = ValidationUtil.requireNonNull(member, "Member");
        this.activity = activity; // Optional: null for membership-only payments.
        this.grossAmount = ValidationUtil.roundMoney(
                ValidationUtil.requirePositive(grossAmount, "Gross Amount")
        );
        this.discountPercent = ValidationUtil.requireRange(discountPercent, 0.0, 100.0, "Discount %");
        this.timestamp = LocalDateTime.now();
        this.status = PaymentStatus.PENDING;
        this.description = ValidationUtil.requireNonBlank(description, "Description");
    }

    public String getPaymentId() {
        return paymentId;
    }

    public Member getMember() {
        return member;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public double getGrossAmount() {
        return grossAmount;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(RECEIPT_DATE_FORMAT);
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public double calculateNetAmount() {
        return ValidationUtil.roundMoney(grossAmount * (1.0 - discountPercent / 100.0));
    }

    public double calculateDiscountAmount() {
        return ValidationUtil.roundMoney(grossAmount - calculateNetAmount());
    }

    /**
     * Template method enforcing lifecycle checks before delegating method-specific validation.
     */
    public final void processPayment() throws InvalidPaymentException {
        if (status != PaymentStatus.PENDING) {
            throw new InvalidPaymentException(
                    "Payment '" + paymentId + "' cannot be processed because its status is " + status + "."
            );
        }
        validateAndExecutePayment();
        this.status = PaymentStatus.COMPLETED;
    }

    protected abstract void validateAndExecutePayment() throws InvalidPaymentException;

    public abstract String getPaymentMethod();

    public abstract String getMethodDetails();

    public void refund() throws InvalidPaymentException {
        if (status != PaymentStatus.COMPLETED) {
            throw new InvalidPaymentException(
                    "Only COMPLETED payments can be refunded. Payment '" + paymentId + "' is " + status + "."
            );
        }
        this.status = PaymentStatus.REFUNDED;
    }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("   SPORTS CLUB PAYMENT RECEIPT\n");
        sb.append("========================================\n");
        sb.append(String.format(Locale.ROOT, "Payment ID   : %s%n", paymentId));
        sb.append(String.format(Locale.ROOT, "Date & Time  : %s%n", getFormattedTimestamp()));
        sb.append(String.format(Locale.ROOT, "Status       : %s%n", status));
        sb.append(String.format(Locale.ROOT, "Member       : %s (%s)%n", member.getFullName(), member.getId()));
        sb.append(String.format(Locale.ROOT, "Tier         : %s%n", member.getMembershipTier()));
        if (activity != null) {
            sb.append(String.format(Locale.ROOT, "Activity     : %s (%s)%n", activity.getName(), activity.getActivityId()));
        }
        sb.append(String.format(Locale.ROOT, "Description  : %s%n", description));
        sb.append("----------------------------------------\n");
        sb.append(String.format(Locale.ROOT, "Method       : %s%n", getPaymentMethod()));
        sb.append(String.format(Locale.ROOT, "Details      : %s%n", getMethodDetails()));
        sb.append("----------------------------------------\n");
        sb.append(String.format(Locale.ROOT, "Gross Amount : $%.2f%n", grossAmount));
        sb.append(String.format(Locale.ROOT, "Discount     : %.1f%% (-$%.2f)%n", discountPercent, calculateDiscountAmount()));
        sb.append(String.format(Locale.ROOT, "Net Amount   : $%.2f%n", calculateNetAmount()));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Payment other)) {
            return false;
        }
        return Objects.equals(this.paymentId, other.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s | %s | $%.2f | %s",
                paymentId, getPaymentMethod(), calculateNetAmount(), status);
    }
}
