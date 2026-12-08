package com.bank.model;

import com.bank.exception.BankException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract base class for all accounts.
 *
 * Demonstrates: abstraction, encapsulation (private state), access modifiers
 * (private / protected / public), method overloading (deposit), and template-style
 * hooks that subclasses override (polymorphism).
 */
public abstract class Account implements Transactable, StatementProvider {
    protected static final int SCALE = 2;

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance = BigDecimal.ZERO.setScale(SCALE);
    private final List<Transaction> history = new ArrayList<>();

    protected Account(String accountNumber, Customer owner, BigDecimal openingDeposit) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number must not be blank.");
        }
        if (owner == null) {
            throw new IllegalArgumentException("Account owner is required.");
        }
        this.accountNumber = accountNumber;
        this.owner = owner;
        if (openingDeposit != null && openingDeposit.signum() > 0) {
            credit(normalise(openingDeposit), TransactionType.DEPOSIT, "Opening deposit");
        }
    }

    // ---------- Abstract members: each account type must define them ----------

    /** Human-readable type, e.g. "Savings". */
    public abstract String getAccountType();

    /** The most that can currently be released from this account (polymorphic rule). */
    public abstract BigDecimal availableToWithdraw();

    /** Month-end processing: interest for savings, maintenance fee for current accounts. */
    public abstract void applyMonthEnd();

    // ---------- Transactable ----------

    /** Overload 1: deposit with a default description. */
    @Override
    public void deposit(BigDecimal amount) throws InvalidAmountException {
        deposit(amount, "Cash deposit");
    }

    /** Overload 2: deposit with a custom description. */
    public void deposit(BigDecimal amount, String description) throws InvalidAmountException {
        BigDecimal value = validatePositive(amount);
        credit(value, TransactionType.DEPOSIT, description);
    }

    @Override
    public void withdraw(BigDecimal amount) throws BankException {
        BigDecimal value = validatePositive(amount);
        ensureAvailable(value);
        debit(value, TransactionType.WITHDRAWAL, "Cash withdrawal");
    }

    /** Used by the bank service for the sending side of a transfer. */
    public void transferOut(BigDecimal amount, String toAccount) throws BankException {
        BigDecimal value = validatePositive(amount);
        ensureAvailable(value);
        debit(value, TransactionType.TRANSFER_OUT, "Transfer to " + toAccount);
    }

    /** Used by the bank service for the receiving side of a transfer. */
    public void transferIn(BigDecimal amount, String fromAccount) throws InvalidAmountException {
        BigDecimal value = validatePositive(amount);
        credit(value, TransactionType.TRANSFER_IN, "Transfer from " + fromAccount);
    }

    @Override
    public BigDecimal getBalance() {
        return balance;
    }

    // ---------- StatementProvider ----------

    @Override
    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public String getStatement() {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(96);
        sb.append(line).append('\n');
        sb.append(String.format("%s Account Statement%n", getAccountType()));
        sb.append(String.format("Account No : %s%n", accountNumber));
        sb.append(String.format("Holder     : %s%n", owner.getName()));
        sb.append(String.format("Balance    : %s%n", balance.toPlainString()));
        sb.append(line).append('\n');
        if (history.isEmpty()) {
            sb.append("No transactions yet.\n");
        } else {
            for (Transaction t : history) {
                sb.append(t).append('\n');
            }
        }
        sb.append(line);
        return sb.toString();
    }

    // ---------- Getters ----------

    public String getAccountNumber() { return accountNumber; }
    public Customer getOwner() { return owner; }

    // ---------- Protected helpers for subclasses ----------

    protected final void credit(BigDecimal amount, TransactionType type, String description) {
        balance = balance.add(amount);
        history.add(new Transaction(type, amount, balance, description));
    }

    protected final void debit(BigDecimal amount, TransactionType type, String description) {
        balance = balance.subtract(amount);
        history.add(new Transaction(type, amount, balance, description));
    }

    protected static BigDecimal normalise(BigDecimal amount) {
        return amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    // ---------- Private helpers ----------

    private BigDecimal validatePositive(BigDecimal amount) throws InvalidAmountException {
        if (amount == null) {
            throw new InvalidAmountException("Amount is required.");
        }
        BigDecimal value = normalise(amount);
        if (value.signum() <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        return value;
    }

    private void ensureAvailable(BigDecimal value) throws InsufficientFundsException {
        BigDecimal available = availableToWithdraw();
        if (value.compareTo(available) > 0) {
            throw new InsufficientFundsException(value, available.max(BigDecimal.ZERO));
        }
    }

    @Override
    public String toString() {
        return String.format("%s[%s, owner=%s, balance=%s]",
                getAccountType(), accountNumber, owner.getName(), balance.toPlainString());
    }
}
