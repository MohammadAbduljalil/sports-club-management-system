package com.sportsclub.model;

import com.sportsclub.exception.ClubException;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents a club payment transaction with discount calculation, receipt formatting, and refund support.
 */
public class Payment {

    public enum Method {
        CASH, CARD, ONLINE
    }

    private final String id;
    private final Member member;
    private final SportsActivity activity;
    private final Method method;
    private final double grossAmount;
    private final double discountPercent;
    private final String description;
    private final LocalDate date;
    private boolean refunded;

    public Payment(String id, Member member, SportsActivity activity, Method method,
                   double grossAmount, double discountPercent, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be blank.");
        }
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        if (Double.isNaN(grossAmount) || Double.isInfinite(grossAmount) || grossAmount <= 0.0) {
            throw new IllegalArgumentException("Gross amount must be greater than 0.");
        }
        if (Double.isNaN(discountPercent) || discountPercent < 0.0 || discountPercent > 100.0) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be blank.");
        }
        this.id = id.trim();
        this.member = member;
        this.activity = activity; // Optional: null for membership fee payments.
        this.method = method;
        this.grossAmount = Math.round(grossAmount * 100.0) / 100.0;
        this.discountPercent = discountPercent;
        this.description = description.trim();
        this.date = LocalDate.now();
        this.refunded = false;
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public Method getMethod() {
        return method;
    }

    public double getGrossAmount() {
        return grossAmount;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isRefunded() {
        return refunded;
    }

    public String getStatus() {
        return refunded ? "REFUNDED" : "PAID";
    }

    public double calculateNetAmount() {
        return Math.round(grossAmount * (1.0 - discountPercent / 100.0) * 100.0) / 100.0;
    }

    public void refund() throws ClubException {
        if (refunded) {
            throw new ClubException("Payment '" + id + "' has already been refunded.");
        }
        this.refunded = true;
    }

    public String getReceipt() {
        return String.format(Locale.ROOT,
                """
                ====================================
                   SPORTS CLUB PAYMENT RECEIPT
                ====================================
                Payment ID  : %s
                Date        : %s
                Status      : %s
                Member      : %s (%s - %s)
                Activity    : %s
                Description : %s
                Method      : %s
                ------------------------------------
                Gross       : $%.2f
                Discount    : %.1f%%
                Net Amount  : $%.2f
                ====================================
                """,
                id, date, getStatus(),
                member.getName(), member.getId(), member.getTier(),
                activity != null ? activity.getName() : "Membership Fee",
                description, method,
                grossAmount, discountPercent, calculateNetAmount());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Payment other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
