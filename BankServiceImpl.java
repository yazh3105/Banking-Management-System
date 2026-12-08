package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.BankException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Account;
import com.bank.model.CurrentAccount;
import com.bank.model.Customer;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory implementation of {@link BankService}. */
public class BankServiceImpl implements BankService {
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private int nextNumber = 100001;

    @Override
    public Account openSavingsAccount(Customer customer, BigDecimal openingDeposit) {
        Account account = new SavingsAccount(newAccountNumber(), customer, openingDeposit);
        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    @Override
    public Account openCurrentAccount(Customer customer, BigDecimal openingDeposit) {
        Account account = new CurrentAccount(newAccountNumber(), customer, openingDeposit);
        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    @Override
    public void deposit(String accountNumber, BigDecimal amount) throws BankException {
        findAccount(accountNumber).deposit(amount);
    }

    @Override
    public void withdraw(String accountNumber, BigDecimal amount) throws BankException {
        findAccount(accountNumber).withdraw(amount);
    }

    @Override
    public void transfer(String fromAccount, String toAccount, BigDecimal amount) throws BankException {
        if (fromAccount.equals(toAccount)) {
            throw new InvalidAmountException("Cannot transfer to the same account.");
        }
        Account from = findAccount(fromAccount);
        Account to = findAccount(toAccount);
        from.transferOut(amount, toAccount);   // validates first; throws before any change
        to.transferIn(amount, fromAccount);
    }

    @Override
    public BigDecimal checkBalance(String accountNumber) throws AccountNotFoundException {
        return findAccount(accountNumber).getBalance();
    }

    @Override
    public List<Transaction> getTransactionHistory(String accountNumber) throws AccountNotFoundException {
        return findAccount(accountNumber).getTransactionHistory();
    }

    @Override
    public String getStatement(String accountNumber) throws AccountNotFoundException {
        return findAccount(accountNumber).getStatement();
    }

    @Override
    public void applyMonthEnd() {
        for (Account account : accounts.values()) {
            account.applyMonthEnd();   // polymorphic call
        }
    }

    @Override
    public Account findAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accountNumber == null ? null : accounts.get(accountNumber.trim());
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    @Override
    public Collection<Account> listAccounts() {
        return Collections.unmodifiableCollection(accounts.values());
    }

    private String newAccountNumber() {
        return "ACC" + (nextNumber++);
    }
}
