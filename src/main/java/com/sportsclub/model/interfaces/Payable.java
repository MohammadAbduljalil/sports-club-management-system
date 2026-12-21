package com.sportsclub.model.interfaces;

/**
 * Capability interface implemented by payable transactions that produce net totals and receipts.
 */
public interface Payable {

    double calculateNetAmount();

    String generateReceipt();
}
