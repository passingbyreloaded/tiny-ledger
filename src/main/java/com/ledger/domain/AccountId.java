package com.ledger.domain;

import java.util.UUID;

import static com.ledger.domain.Validations.checkRequired;
import static java.util.UUID.randomUUID;

public record AccountId(UUID id) {

    public AccountId {
        checkRequired(id, "account id");
    }

    public static AccountId newAccountId() {
        return new AccountId(randomUUID());
    }
}
