package com.ledger.app;

import com.ledger.domain.Transaction;
import com.ledger.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(UUID id,
                                  TransactionType type,
                                  BigDecimal amount,
                                  BigDecimal resultingBalance,
                                  Instant recordedAt) {

    public static TransactionResponse transactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.id().id(),
                transaction.type(),
                transaction.amount().amount(),
                transaction.resultingBalance().amount(),
                transaction.recordedAt()
        );
    }
}
