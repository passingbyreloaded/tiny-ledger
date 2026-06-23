package com.ledger.app;

import com.ledger.domain.Account;
import com.ledger.domain.AccountId;
import java.util.Optional;

public interface AccountRepository {

    Optional<Account> findById(AccountId accountId);

    void save(Account account);
}
