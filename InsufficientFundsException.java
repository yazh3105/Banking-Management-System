package com.bank.exception;

import java.math.BigDecimal;

/** Thrown when a withdrawal or transfer exceeds what the account may release. */
public class InsufficientFundsException extends BankException {
    private static final long serialVersionUID = 1L;

    public InsufficientFundsException(BigDecimal requested, BigDecimal available) {
        super("Insufficient funds: requested " + requested + " but only " + available + " is available.");
    }
}
