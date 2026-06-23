package com.ledger.app;

import com.ledger.domain.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static com.ledger.domain.Account.account;

public class AccountService {

    private final AccountRepository accountRepository;
    private final Clock clock;

    public AccountService(AccountRepository accountRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    public Account openAccount() {
        final var account = account();
        accountRepository.save(account);
        return account;
    }

    public Transaction createTransaction(AccountId accountId, TransactionType type, BigDecimal amount) {
        final var account = getAccount(accountId);
        final var recording = account.addTransaction(type, new Money(amount), clock.instant());
        accountRepository.save(recording.account());
        return recording.transaction();
    }

    public BigDecimal currentBalance(AccountId accountId) {
        return getAccount(accountId).balance().amount();
    }

    public List<Transaction> transactionHistory(AccountId accountId) {
        return getAccount(accountId).transactions();
    }

    private Account getAccount(AccountId accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
