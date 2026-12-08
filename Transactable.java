package com.bank.model;

import com.bank.exception.BankException;
import com.bank.exception.InvalidAmountException;
import java.math.BigDecimal;

/** Interface: the contract every money-holding account must honour. */
public interface Transactable {
    void deposit(BigDecimal amount) throws InvalidAmountException;

    void withdraw(BigDecimal amount) throws BankException;

    BigDecimal getBalance();
}
