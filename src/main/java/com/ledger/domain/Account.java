package com.ledger.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.ledger.domain.AccountId.newAccountId;
import static com.ledger.domain.Money.zero;
import static com.ledger.domain.Transaction.transaction;
import static com.ledger.domain.TransactionType.DEPOSIT;
import static com.ledger.domain.TransactionType.WITHDRAWAL;
import static com.ledger.domain.Validations.checkRequired;
import static com.ledger.domain.Validations.checkThat;

public record Account(AccountId id,
                      Money balance,
                      List<Transaction> transactions) {

    public Account {
        checkRequired(id, "id");
        checkRequired(balance, "balance");
        checkRequired(transactions, "transactions");
        transactions = List.copyOf(transactions);
    }

    public static Account account() {
        return new Account(newAccountId(), zero(), List.of());
    }

    public RecordedTransaction addTransaction(TransactionType type, Money amount, Instant now) {
        checkThat(amount.isPositive(), "Amount must be positive");
        return switch (type) {
            case DEPOSIT -> deposit(amount, now);
            case WITHDRAWAL -> withdraw(amount, now);
        };
    }

    private RecordedTransaction deposit(Money amount, Instant now) {
        final var resultingBalance = balance.add(amount);
        return recordTransaction(DEPOSIT, amount, resultingBalance, now);
    }

    private RecordedTransaction withdraw(Money amount, Instant now) {
        checkThat(balance.isNotLessThan(amount), "Amount cannot overdraw account balance");
        final var resultingBalance = balance.subtract(amount);
        return recordTransaction(WITHDRAWAL, amount, resultingBalance, now);
    }

    private RecordedTransaction recordTransaction(TransactionType type,
                                                  Money amount,
                                                  Money resultingBalance,
                                                  Instant now) {
        final var transaction = transaction(type, amount, resultingBalance, now);
        final var updatedTransactions = new ArrayList<>(transactions);
        updatedTransactions.add(transaction);
        return new RecordedTransaction(new Account(id, resultingBalance, updatedTransactions), transaction);
    }

    public record RecordedTransaction(Account account, Transaction transaction) {

        public RecordedTransaction {
            checkRequired(account, "account");
            checkRequired(transaction, "transaction");
        }
    }
}
