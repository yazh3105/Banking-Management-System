package com.bank;

import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.service.BankService;
import com.bank.service.BankServiceImpl;
import java.math.BigDecimal;

/** Non-interactive walkthrough showing every feature (run with: java -cp out com.bank.Demo). */
public class Demo {
    public static void main(String[] args) throws BankException {
        BankService bank = new BankServiceImpl();

        Account savings = bank.openSavingsAccount(new Customer("CUST0001", "Asha Rao", "asha@example.com", "9000000001"), new BigDecimal("2000"));
        Account current = bank.openCurrentAccount(new Customer("CUST0002", "Ravi Kumar", "ravi@example.com", "9000000002"), new BigDecimal("1000"));

        bank.deposit(savings.getAccountNumber(), new BigDecimal("750.50"));
        bank.withdraw(savings.getAccountNumber(), new BigDecimal("300"));
        bank.transfer(savings.getAccountNumber(), current.getAccountNumber(), new BigDecimal("500"));
        bank.withdraw(current.getAccountNumber(), new BigDecimal("2000"));   // uses overdraft

        try {
            bank.withdraw(savings.getAccountNumber(), new BigDecimal("999999"));
        } catch (BankException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        bank.applyMonthEnd();

        System.out.println(bank.getStatement(savings.getAccountNumber()));
        System.out.println();
        System.out.println(bank.getStatement(current.getAccountNumber()));
    }
}
