package com.erp.feepayment.exception;

/**
 * Thrown when a STUDENT attempts to access/modify a bill or payment that
 * does not belong to their own roll number.
 */
public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
