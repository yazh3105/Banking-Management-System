package com.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Savings account: must keep a minimum balance and earns monthly interest. */
public class SavingsAccount extends Account {
    public static final BigDecimal MINIMUM_BALANCE = new BigDecimal("500.00");
    private static final BigDecimal ANNUAL_RATE = new BigDecimal("0.04");

    public SavingsAccount(String accountNumber, Customer owner, BigDecimal openingDeposit) {
        super(accountNumber, owner, requireMinimum(openingDeposit));
    }

    private static BigDecimal requireMinimum(BigDecimal openingDeposit) {
        if (openingDeposit == null || openingDeposit.compareTo(MINIMUM_BALANCE) < 0) {
            throw new IllegalArgumentException("Savings accounts need an opening deposit of at least " + MINIMUM_BALANCE);
        }
        return openingDeposit;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public BigDecimal availableToWithdraw() {
        return getBalance().subtract(MINIMUM_BALANCE);
    }

    @Override
    public void applyMonthEnd() {
        BigDecimal interest = getBalance()
                .multiply(ANNUAL_RATE)
                .divide(new BigDecimal("12"), SCALE, RoundingMode.HALF_UP);
        if (interest.signum() > 0) {
            credit(interest, TransactionType.INTEREST, "Monthly interest at 4% p.a.");
        }
    }
}
