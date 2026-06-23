package com.ledger.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import spark.Spark;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;

import static java.net.http.HttpClient.newHttpClient;
import static java.time.ZoneOffset.UTC;
import static java.util.UUID.randomUUID;
import static org.assertj.core.api.Assertions.assertThat;

class LedgerFunctionalTest {

    private static final int PORT = 4578;
    private static final HttpClient CLIENT = newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @BeforeAll
    static void startServer() {
        var clock = Clock.fixed(Instant.parse("2026-06-23T08:00:00Z"), UTC);
        var ledgerService = new AccountService(new InMemoryAccountRepository(), clock);

        new LedgerHttpServer(ledgerService).start(PORT);
    }

    @AfterAll
    static void stopServer() {
        Spark.stop();
        Spark.awaitStop();
    }

    @Test
    void createsAccountWithZeroBalanceAndEmptyHistory() throws Exception {
        //when
        var response = createAccount();

        //then
        var account = json(response);
        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(account.get("id").asText()).isNotBlank();
        assertThat(account.get("balance").decimalValue()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(account.get("transactions")).isEmpty();
    }

    @Test
    void createsTransactionsAndShowsBalanceAndHistory() throws Exception {
        //given
        var accountId = accountId(createAccount());

        //when
        var deposit = createTransaction(accountId, "DEPOSIT", "100.00");
        var withdrawal = createTransaction(accountId, "WITHDRAWAL", "25.50");
        var balance = getBalance(accountId);
        var history = getTransactionHistory(accountId);

        //then
        assertThat(deposit.statusCode()).isEqualTo(201);
        assertThat(withdrawal.statusCode()).isEqualTo(201);

        assertThat(balance.statusCode()).isEqualTo(200);
        assertThat(new BigDecimal(balance.body())).isEqualByComparingTo(new BigDecimal("74.50"));

        var historyJson = json(history);
        assertThat(history.statusCode()).isEqualTo(200);
        assertThat(historyJson).hasSize(2);
        assertTransaction(historyJson.get(0), "DEPOSIT", "100.00", "100.00");
        assertTransaction(historyJson.get(1), "WITHDRAWAL", "25.50", "74.50");
    }

    @Test
    void returnsBadRequestForInvalidTransactionAmount() throws Exception {
        //given
        var accountId = accountId(createAccount());
        createTransaction(accountId, "DEPOSIT", "100.00");

        //when
        var response = createTransaction(accountId, "WITHDRAWAL", "0.001");

        //then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).isEqualTo("{\"error\":\"Amount must not exceed scale 2\"}");
    }

    @Test
    void returnsBadRequestForOverdraft() throws Exception {
        //given
        var accountId = accountId(createAccount());

        //when
        var response = createTransaction(accountId, "WITHDRAWAL", "0.01");

        //then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).isEqualTo("{\"error\":\"Amount cannot overdraw account balance\"}");
    }

    @Test
    void returnsNotFoundForUnknownAccount() throws Exception {
        //given
        var unknownAccountId = randomUUID();

        //when
        var response = getBalance(unknownAccountId.toString());

        //then
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("Account not found");
    }

    private HttpResponse<String> createAccount() throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(uri("/accounts"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> createTransaction(String accountId, String type, String amount) throws IOException, InterruptedException {
        var body = """
            {"type":"%s","amount":%s}
            """.formatted(type, amount);

        var request = HttpRequest.newBuilder(uri("/accounts/%s/transactions".formatted(accountId)))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> getBalance(String accountId) throws IOException, InterruptedException {
        return get("/accounts/%s/balance".formatted(accountId));
    }

    private HttpResponse<String> getTransactionHistory(String accountId) throws IOException, InterruptedException {
        return get("/accounts/%s/transactions".formatted(accountId));
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return CLIENT.send(
                HttpRequest.newBuilder(uri(path)).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private void assertTransaction(JsonNode transaction, String type, String amount, String resultingBalance) {
        assertThat(transaction.get("id").asText()).isNotBlank();
        assertThat(transaction.get("type").asText()).isEqualTo(type);
        assertThat(transaction.get("amount").decimalValue()).isEqualByComparingTo(new BigDecimal(amount));
        assertThat(transaction.get("resultingBalance").decimalValue()).isEqualByComparingTo(new BigDecimal(resultingBalance));
        assertThat(transaction.get("recordedAt").asText()).isEqualTo("2026-06-23T08:00:00Z");
    }

    private JsonNode json(HttpResponse<String> response) throws IOException {
        return OBJECT_MAPPER.readTree(response.body());
    }

    private String accountId(HttpResponse<String> response) throws IOException {
        return json(response).get("id").asText();
    }

    private URI uri(String path) {
        return URI.create("http://localhost:%d%s".formatted(PORT, path));
    }
}
