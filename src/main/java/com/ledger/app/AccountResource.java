package com.ledger.app;

import com.ledger.domain.AccountId;
import spark.Request;
import spark.Route;

import java.util.UUID;

import static com.ledger.app.AccountResponse.accountResponse;
import static com.ledger.app.JsonHelper.fromJson;
import static com.ledger.app.ResourceHelper.created;
import static com.ledger.app.ResourceHelper.ok;
import static com.ledger.app.TransactionResponse.transactionResponse;
import static spark.Spark.*;

public class AccountResource {

    private final AccountService accountService;

    public AccountResource(AccountService accountService) {
        this.accountService = accountService;
    }

    public void register() {
        path("/accounts", () -> {
            post("", createAccount());

            path("/:accountId", () -> {
                post("/transactions", createTransaction());
                get("/balance", currentBalance());
                get("/transactions", transactionHistory());
            });
        });
    }

    private Route createAccount() {
        return (request, response) -> {
            final var account = accountService.openAccount();
            return created(response, accountResponse(account));
        };
    }

    private Route createTransaction() {
        return (request, response) -> {
            final var transactionRequest = fromJson(request.body(), TransactionRequest.class);
            final var transaction = accountService.createTransaction(accountId(request),
                    transactionRequest.type(), transactionRequest.amount());
            return created(response, transactionResponse(transaction));
        };
    }

    private Route currentBalance() {
        return (request, response) -> {
            final var balance = accountService.currentBalance(accountId(request));
            return ok(response, balance);
        };
    }

    private Route transactionHistory() {
        return (request, response) -> {
            final var transactions = accountService.transactionHistory(accountId(request));
            return ok(response, transactions.stream()
                    .map(TransactionResponse::transactionResponse)
                    .toList());
        };
    }

    private AccountId accountId(Request request) {
        final var id = request.params(":accountId");
        return new AccountId(UUID.fromString(id));
    }
}
