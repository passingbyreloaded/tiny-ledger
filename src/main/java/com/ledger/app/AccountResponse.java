package com.ledger.app;

import com.ledger.domain.Account;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AccountResponse(UUID id, BigDecimal balance, List<TransactionResponse> transactions) {

    public static AccountResponse accountResponse(Account account) {
        return new AccountResponse(
                account.id().id(),
                account.balance().amount(),
                account.transactions().stream()
                        .map(TransactionResponse::transactionResponse)
                        .toList()
        );
    }
}
