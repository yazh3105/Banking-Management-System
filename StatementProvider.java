package com.bank.model;

import java.util.List;

/** Interface: anything that can produce a printable statement and expose its history. */
public interface StatementProvider {
    List<Transaction> getTransactionHistory();

    String getStatement();
}
