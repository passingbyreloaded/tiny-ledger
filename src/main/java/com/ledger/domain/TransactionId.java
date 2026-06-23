package com.ledger.domain;

import java.util.UUID;

import static com.ledger.domain.Validations.checkRequired;
import static java.util.UUID.randomUUID;

public record TransactionId(UUID id) {

    public TransactionId {
        checkRequired(id, "transaction id");
    }

    public static TransactionId newTransactionId() {
        return new TransactionId(randomUUID());
    }
}
