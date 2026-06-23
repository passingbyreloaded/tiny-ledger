package com.ledger.app;

import static spark.Spark.awaitInitialization;
import static spark.Spark.port;

public class LedgerHttpServer {

    private final ExceptionResource exceptionResource;
    private final AccountResource accountResource;

    public LedgerHttpServer(AccountService accountResource) {
        this(new ExceptionResource(), new AccountResource(accountResource));
    }

    private LedgerHttpServer(ExceptionResource exceptionResource, AccountResource accountResource) {
        this.exceptionResource = exceptionResource;
        this.accountResource = accountResource;
    }

    public void start(int httpPort) {
        port(httpPort);
        exceptionResource.register();
        accountResource.register();
        awaitInitialization();
    }
}
