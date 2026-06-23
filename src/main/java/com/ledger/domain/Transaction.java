package com.ledger.domain;

import java.time.Instant;

import static com.ledger.domain.TransactionId.newTransactionId;
import static com.ledger.domain.Validations.checkRequired;

public record Transaction(TransactionId id,
                          TransactionType type,
                          Money amount,
                          Money resultingBalance,
                          Instant recordedAt) {

    public Transaction {
        checkRequired(id, "id");
        checkRequired(type, "type");
        checkRequired(amount, "amount");
        checkRequired(resultingBalance, "resultingBalance");
        checkRequired(recordedAt, "recordedAt");
    }

    public static Transaction transaction(TransactionType type,
                                          Money amount,
                                          Money resultingBalance,
                                          Instant recordedAt) {

        return new Transaction(
                newTransactionId(),
                type,
                amount,
                resultingBalance,
                recordedAt
        );
    }
}
