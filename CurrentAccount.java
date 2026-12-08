package com.bank.model;

import java.math.BigDecimal;

/** Current account: allows an overdraft and charges a monthly maintenance fee. */
public class CurrentAccount extends Account {
    private static final BigDecimal OVERDRAFT_LIMIT = new BigDecimal("5000.00");
    private static final BigDecimal MONTHLY_FEE = new BigDecimal("50.00");

    public CurrentAccount(String accountNumber, Customer owner, BigDecimal openingDeposit) {
        super(accountNumber, owner, openingDeposit);
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    @Override
    public BigDecimal availableToWithdraw() {
        return getBalance().add(OVERDRAFT_LIMIT);
    }

    @Override
    public void applyMonthEnd() {
        debit(MONTHLY_FEE, TransactionType.FEE, "Monthly maintenance fee");
    }

    public BigDecimal getOverdraftLimit() {
        return OVERDRAFT_LIMIT;
    }
}
