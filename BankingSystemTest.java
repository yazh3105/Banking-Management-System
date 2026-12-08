package com.bank;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.BankException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.TransactionType;
import com.bank.service.BankService;
import com.bank.service.BankServiceImpl;
import java.math.BigDecimal;

/** Dependency-free test runner: java -cp out com.bank.BankingSystemTest */
public class BankingSystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        run("deposit increases balance", BankingSystemTest::depositIncreasesBalance);
        run("withdraw decreases balance", BankingSystemTest::withdrawDecreasesBalance);
        run("savings enforces minimum balance", BankingSystemTest::savingsMinimumBalance);
        run("current allows overdraft up to limit", BankingSystemTest::currentOverdraft);
        run("invalid amounts rejected", BankingSystemTest::invalidAmounts);
        run("transfer moves money atomically", BankingSystemTest::transferWorks);
        run("failed transfer changes nothing", BankingSystemTest::failedTransferNoChange);
        run("history records every transaction", BankingSystemTest::historyRecorded);
        run("month-end is polymorphic", BankingSystemTest::monthEndPolymorphism);
        run("unknown account throws", BankingSystemTest::unknownAccount);
        run("savings opening deposit minimum", BankingSystemTest::savingsOpeningMinimum);
        run("history list is read-only", BankingSystemTest::historyReadOnly);

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    private interface Check { void run() throws Exception; }

    private static void run(String name, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + " -> " + t);
        }
    }

    private static void eq(String expected, BigDecimal actual) {
        if (!new BigDecimal(expected).equals(actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void isTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static Customer cust(String id) {
        return new Customer(id, "Test " + id, id + "@example.com", "0000000000");
    }

    private static void depositIncreasesBalance() throws Exception {
        Account a = new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("1000"));
        a.deposit(new BigDecimal("250.25"));
        eq("1250.25", a.getBalance());
    }

    private static void withdrawDecreasesBalance() throws Exception {
        Account a = new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("1000"));
        a.withdraw(new BigDecimal("400"));
        eq("600.00", a.getBalance());
    }

    private static void savingsMinimumBalance() throws Exception {
        Account a = new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("1000"));
        try {
            a.withdraw(new BigDecimal("600"));
            throw new AssertionError("should have failed");
        } catch (InsufficientFundsException expected) { /* ok */ }
        a.withdraw(new BigDecimal("500"));
        eq("500.00", a.getBalance());
    }

    private static void currentOverdraft() throws Exception {
        Account a = new BankServiceImpl().openCurrentAccount(cust("C1"), new BigDecimal("100"));
        a.withdraw(new BigDecimal("5100"));
        eq("-5000.00", a.getBalance());
        try {
            a.withdraw(new BigDecimal("0.01"));
            throw new AssertionError("should have failed");
        } catch (InsufficientFundsException expected) { /* ok */ }
    }

    private static void invalidAmounts() throws Exception {
        Account a = new BankServiceImpl().openCurrentAccount(cust("C1"), new BigDecimal("100"));
        for (BigDecimal bad : new BigDecimal[] { null, BigDecimal.ZERO, new BigDecimal("-5") }) {
            try {
                a.deposit(bad);
                throw new AssertionError("deposit should reject " + bad);
            } catch (InvalidAmountException expected) { /* ok */ }
            try {
                a.withdraw(bad);
                throw new AssertionError("withdraw should reject " + bad);
            } catch (InvalidAmountException expected) { /* ok */ }
        }
    }

    private static void transferWorks() throws Exception {
        BankService bank = new BankServiceImpl();
        Account a = bank.openSavingsAccount(cust("C1"), new BigDecimal("2000"));
        Account b = bank.openCurrentAccount(cust("C2"), new BigDecimal("100"));
        bank.transfer(a.getAccountNumber(), b.getAccountNumber(), new BigDecimal("700"));
        eq("1300.00", a.getBalance());
        eq("800.00", b.getBalance());
    }

    private static void failedTransferNoChange() throws Exception {
        BankService bank = new BankServiceImpl();
        Account a = bank.openSavingsAccount(cust("C1"), new BigDecimal("600"));
        Account b = bank.openCurrentAccount(cust("C2"), new BigDecimal("100"));
        try {
            bank.transfer(a.getAccountNumber(), b.getAccountNumber(), new BigDecimal("500"));
            throw new AssertionError("should have failed");
        } catch (InsufficientFundsException expected) { /* ok */ }
        eq("600.00", a.getBalance());
        eq("100.00", b.getBalance());
    }

    private static void historyRecorded() throws Exception {
        Account a = new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("1000"));
        a.deposit(new BigDecimal("10"));
        a.withdraw(new BigDecimal("5"));
        isTrue(a.getTransactionHistory().size() == 3, "expected 3 entries");
        isTrue(a.getTransactionHistory().get(0).getType() == TransactionType.DEPOSIT, "first is opening deposit");
        isTrue(a.getTransactionHistory().get(2).getType() == TransactionType.WITHDRAWAL, "last is withdrawal");
    }

    private static void monthEndPolymorphism() throws Exception {
        BankService bank = new BankServiceImpl();
        Account s = bank.openSavingsAccount(cust("C1"), new BigDecimal("1200"));
        Account c = bank.openCurrentAccount(cust("C2"), new BigDecimal("1000"));
        bank.applyMonthEnd();
        eq("1204.00", s.getBalance());   // 1200 * 4% / 12 = 4.00
        eq("950.00", c.getBalance());    // 1000 - 50 fee
    }

    private static void unknownAccount() {
        try {
            new BankServiceImpl().checkBalance("NOPE");
            throw new AssertionError("should have failed");
        } catch (AccountNotFoundException expected) { /* ok */ }
    }

    private static void savingsOpeningMinimum() {
        try {
            new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("100"));
            throw new AssertionError("should have failed");
        } catch (IllegalArgumentException expected) { /* ok */ }
    }

    private static void historyReadOnly() throws Exception {
        Account a = new BankServiceImpl().openSavingsAccount(cust("C1"), new BigDecimal("1000"));
        try {
            a.getTransactionHistory().clear();
            throw new AssertionError("history should be unmodifiable");
        } catch (UnsupportedOperationException expected) { /* ok */ }
    }
}
