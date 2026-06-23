package com.ledger;

import com.ledger.app.InMemoryAccountRepository;
import com.ledger.app.LedgerHttpServer;
import com.ledger.app.AccountService;
import java.time.Clock;

public class Main {

    public static void main(String[] args) {
        final var port = Integer.parseInt(System.getenv().getOrDefault("PORT", "4567"));

        final var accountService = new AccountService(
            new InMemoryAccountRepository(),
            Clock.systemUTC()
        );

        new LedgerHttpServer(accountService).start(port);
    }
}
