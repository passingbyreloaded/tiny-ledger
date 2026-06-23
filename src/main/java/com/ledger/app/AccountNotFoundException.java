package com.ledger.app;

import com.ledger.domain.AccountId;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(AccountId id) {
        super("Account not found: " + id);
    }
}
