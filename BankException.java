package com.bank.exception;

/** Base class for all checked banking errors (inheritance hierarchy for exceptions). */
public class BankException extends Exception {
    private static final long serialVersionUID = 1L;

    public BankException(String message) {
        super(message);
    }
}
