package com.bank.exception;

/** Thrown when an amount is null, zero, or negative. */
public class InvalidAmountException extends BankException {
    private static final long serialVersionUID = 1L;

    public InvalidAmountException(String message) {
        super(message);
    }
}
