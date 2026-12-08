package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/** Service contract for the banking system (programming to an interface). */
public interface BankService {
    Account openSavingsAccount(Customer customer, BigDecimal openingDeposit);

    Account openCurrentAccount(Customer customer, BigDecimal openingDeposit);

    void deposit(String accountNumber, BigDecimal amount) throws BankException;

    void withdraw(String accountNumber, BigDecimal amount) throws BankException;

    void transfer(String fromAccount, String toAccount, BigDecimal amount) throws BankException;

    BigDecimal checkBalance(String accountNumber) throws AccountNotFoundException;

    List<Transaction> getTransactionHistory(String accountNumber) throws AccountNotFoundException;

    String getStatement(String accountNumber) throws AccountNotFoundException;

    void applyMonthEnd();

    Account findAccount(String accountNumber) throws AccountNotFoundException;

    Collection<Account> listAccounts();
}
