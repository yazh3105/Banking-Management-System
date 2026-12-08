package com.bank;

import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;
import com.bank.service.BankServiceImpl;
import java.math.BigDecimal;
import java.util.Scanner;

/** Console front-end for the Banking Management System. */
public class Main {
    private final BankService bank = new BankServiceImpl();
    private final Scanner in = new Scanner(System.in);
    private int customerCounter = 1;

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("=== Banking Management System ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option");
            try {
                switch (choice) {
                    case "1": openAccount(); break;
                    case "2": deposit(); break;
                    case "3": withdraw(); break;
                    case "4": checkBalance(); break;
                    case "5": history(); break;
                    case "6": transfer(); break;
                    case "7": listAccounts(); break;
                    case "8": bank.applyMonthEnd(); System.out.println("Month-end processing applied to all accounts."); break;
                    case "0": running = false; System.out.println("Thank you for banking with us."); break;
                    default: System.out.println("Invalid option. Please try again.");
                }
            } catch (BankException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Open account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Check balance");
        System.out.println("5. Transaction history");
        System.out.println("6. Transfer");
        System.out.println("7. List accounts");
        System.out.println("8. Apply month-end (interest / fees)");
        System.out.println("0. Exit");
    }

    private void openAccount() {
        String name = prompt("Customer name");
        String email = prompt("Email");
        String phone = prompt("Phone");
        String type = prompt("Account type (S = Savings, C = Current)").toUpperCase();
        BigDecimal opening = readAmount("Opening deposit");
        Customer customer = new Customer("CUST" + String.format("%04d", customerCounter++), name, email, phone);
        Account account = type.equals("C")
                ? bank.openCurrentAccount(customer, opening)
                : bank.openSavingsAccount(customer, opening);
        System.out.println("Account opened: " + account.getAccountNumber() + " (" + account.getAccountType() + ")");
    }

    private void deposit() throws BankException {
        bank.deposit(prompt("Account number"), readAmount("Amount"));
        System.out.println("Deposit successful.");
    }

    private void withdraw() throws BankException {
        bank.withdraw(prompt("Account number"), readAmount("Amount"));
        System.out.println("Withdrawal successful.");
    }

    private void checkBalance() throws BankException {
        String number = prompt("Account number");
        System.out.println("Balance: " + bank.checkBalance(number).toPlainString());
    }

    private void history() throws BankException {
        String number = prompt("Account number");
        System.out.println(bank.getStatement(number));
    }

    private void transfer() throws BankException {
        String from = prompt("From account");
        String to = prompt("To account");
        bank.transfer(from, to, readAmount("Amount"));
        System.out.println("Transfer successful.");
    }

    private void listAccounts() {
        if (bank.listAccounts().isEmpty()) {
            System.out.println("No accounts yet.");
            return;
        }
        for (Account a : bank.listAccounts()) {
            System.out.println(a);
        }
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private BigDecimal readAmount(String label) {
        String raw = prompt(label);
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid amount.");
        }
    }
}
