package com.ledger.app;

import com.ledger.domain.TransactionType;

import java.math.BigDecimal;

import static com.ledger.domain.Validations.checkRequired;

public record TransactionRequest(TransactionType type, BigDecimal amount) {

    public TransactionRequest {
        checkRequired(type, "type");
        checkRequired(amount, "amount");
    }
}
