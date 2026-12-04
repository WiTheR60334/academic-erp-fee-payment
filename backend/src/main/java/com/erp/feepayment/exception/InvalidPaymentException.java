package com.erp.feepayment.exception;

/**
 * Thrown for business-rule violations during payment processing, e.g.
 * overpayment beyond the balance due, zero/negative amount, or attempting
 * to pay an already-settled bill.
 */
public class InvalidPaymentException extends RuntimeException {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
