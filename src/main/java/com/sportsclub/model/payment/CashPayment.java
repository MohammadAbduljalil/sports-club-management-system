package com.sportsclub.model.payment;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Member;
import com.sportsclub.util.ValidationUtil;

import java.util.Locale;

/**
 * Payment settled in physical cash with change calculation.
 */
public class CashPayment extends Payment {

    private final double amountTendered;

    public CashPayment(String paymentId, Member member, SportsActivity activity,
                       double grossAmount, double discountPercent, String description,
                       double amountTendered) throws InvalidInputException {
        super(paymentId, member, activity, grossAmount, discountPercent, description);
        this.amountTendered = ValidationUtil.roundMoney(
                ValidationUtil.requireNonNegative(amountTendered, "Amount Tendered")
        );
    }

    public double getAmountTendered() {
        return amountTendered;
    }

    public double getChangeDue() {
        return ValidationUtil.roundMoney(Math.max(0.0, amountTendered - calculateNetAmount()));
    }

    @Override
    protected void validateAndExecutePayment() throws InvalidPaymentException {
        double netAmount = calculateNetAmount();
        if (amountTendered + 1e-9 < netAmount) {
            throw new InvalidPaymentException(
                    String.format(
                            Locale.ROOT,
                            "Insufficient cash tendered. Net amount is $%.2f but received $%.2f.",
                            netAmount, amountTendered
                    )
            );
        }
    }

    @Override
    public String getPaymentMethod() {
        return "Cash";
    }

    @Override
    public String getMethodDetails() {
        return String.format(Locale.ROOT, "Tendered $%.2f, Change $%.2f", amountTendered, getChangeDue());
    }
}
