package com.badwallet.payment.presentation.exception;

public class PaymentProcessException extends RuntimeException {
    public PaymentProcessException(String message) {
        super(message);
    }
    public PaymentProcessException(String message, Throwable cause) {
        super(message, cause);
    }
}
