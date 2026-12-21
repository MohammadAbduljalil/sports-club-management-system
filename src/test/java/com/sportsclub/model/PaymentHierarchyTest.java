package com.sportsclub.model;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.model.interfaces.Payable;
import com.sportsclub.model.payment.CardPayment;
import com.sportsclub.model.payment.CashPayment;
import com.sportsclub.model.payment.OnlinePayment;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.payment.PaymentStatus;
import com.sportsclub.model.person.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentHierarchyTest {

    private Member member;

    @BeforeEach
    void setUp() throws InvalidInputException {
        member = new Member("MEM-001", "Omar Hassan", "omar@club.edu", "+201005550101");
    }

    @Test
    @DisplayName("CashPayment calculates change accurately and rejects insufficient cash")
    void cashPaymentBehavior() throws InvalidInputException, InvalidPaymentException {
        CashPayment exact = new CashPayment("PAY-1", member, null, 50.0, 10.0, "Membership", 45.0);
        assertEquals(45.0, exact.calculateNetAmount());
        assertEquals(5.0, exact.calculateDiscountAmount());
        assertEquals(0.0, exact.getChangeDue());
        assertEquals(PaymentStatus.PENDING, exact.getStatus());

        exact.processPayment();
        assertEquals(PaymentStatus.COMPLETED, exact.getStatus());

        CashPayment overpaid = new CashPayment("PAY-2", member, null, 50.0, 0.0, "Membership", 70.0);
        overpaid.processPayment();
        assertEquals(20.0, overpaid.getChangeDue());

        CashPayment shortCash = new CashPayment("PAY-3", member, null, 50.0, 0.0, "Membership", 49.99);
        assertThrows(InvalidPaymentException.class, shortCash::processPayment);
        assertEquals(PaymentStatus.PENDING, shortCash.getStatus());
    }

    @Test
    @DisplayName("CardPayment masks card number securely and rejects invalid card numbers")
    void cardPaymentMaskingAndValidation() throws InvalidInputException, InvalidPaymentException {
        CardPayment card = new CardPayment("PAY-4", member, null, 100.0, 20.0, "VIP fee",
                "Omar Hassan", "Visa", "4532-1234 5678 9012");
        assertEquals("****-****-****-9012", card.getMaskedCardNumber());
        card.processPayment();
        assertEquals(80.0, card.calculateNetAmount());
        assertTrue(card.getMethodDetails().contains("****-****-****-9012"));
        assertFalse(card.generateReceipt().contains("4532123456789012"));

        assertThrows(InvalidPaymentException.class, () -> new CardPayment(
                "PAY-5", member, null, 50.0, 0.0, "Bad", "Omar", "Visa", "12345"));
        assertThrows(InvalidPaymentException.class, () -> new CardPayment(
                "PAY-6", member, null, 50.0, 0.0, "Bad", "Omar", "Visa", "45321234ABCD9012"));
    }

    @Test
    @DisplayName("OnlinePayment validates reference format and generates Payable receipt")
    void onlinePaymentAndReceipt() throws InvalidInputException, InvalidPaymentException {
        OnlinePayment online = new OnlinePayment("PAY-7", member, null, 60.0, 15.0, "Class fee",
                "InstaPay", "TXN_2026-09", "omar@instapay");
        assertInstanceOf(Payable.class, online);
        online.processPayment();

        assertEquals(51.0, online.calculateNetAmount());
        String receipt = online.generateReceipt();
        assertTrue(receipt.contains("PAY-7"));
        assertTrue(receipt.contains("Online"));
        assertTrue(receipt.contains("InstaPay"));
        assertTrue(receipt.contains("TXN_2026-09"));
        assertTrue(receipt.contains("$51.00"));

        assertThrows(InvalidPaymentException.class, () -> new OnlinePayment(
                "PAY-8", member, null, 50.0, 0.0, "Bad", "PayPal", "abc", "omar@pp"));
        assertThrows(InvalidPaymentException.class, () -> new OnlinePayment(
                "PAY-9", member, null, 50.0, 0.0, "Bad", "PayPal", "bad ref!", "omar@pp"));
    }

    @Test
    @DisplayName("Payment lifecycle enforces PENDING -> COMPLETED -> REFUNDED transitions")
    void lifecycleStateTransitions() throws InvalidInputException, InvalidPaymentException {
        Payment p = new CashPayment("PAY-10", member, null, 40.0, 0.0, "Pass", 40.0);

        // Cannot refund a PENDING payment
        assertThrows(InvalidPaymentException.class, p::refund);

        p.processPayment();
        assertEquals(PaymentStatus.COMPLETED, p.getStatus());

        // Cannot double-process a COMPLETED payment
        assertThrows(InvalidPaymentException.class, p::processPayment);

        p.refund();
        assertEquals(PaymentStatus.REFUNDED, p.getStatus());

        // Cannot refund twice or re-process a refunded payment
        assertThrows(InvalidPaymentException.class, p::refund);
        assertThrows(InvalidPaymentException.class, p::processPayment);
    }

    @Test
    @DisplayName("Discount bounds allow 0% and 100% and reject out-of-range values")
    void discountBoundaryChecks() throws InvalidInputException {
        Payment zero = new CashPayment("PAY-11", member, null, 50.0, 0.0, "Full", 50.0);
        Payment full = new CashPayment("PAY-12", member, null, 50.0, 100.0, "Comp", 0.0);
        assertEquals(50.0, zero.calculateNetAmount());
        assertEquals(0.0, full.calculateNetAmount());

        assertThrows(InvalidInputException.class, () -> new CashPayment(
                "PAY-13", member, null, 50.0, -0.1, "Neg", 50.0));
        assertThrows(InvalidInputException.class, () -> new CashPayment(
                "PAY-14", member, null, 50.0, 100.1, "Over", 50.0));
    }
}
