# Tiny Ledger

A small Java Spark API for recording deposits and withdrawals, checking an account balance, and reading transaction history.

This implementation supports multiple independent accounts, but only deposits and withdrawals against a single account at a time. Inter-account transfers and full double-entry accounting are out of scope.

The code uses a light domain/app structure:

- `domain`: domain models, microtypes.
- `app`: use cases, HTTP resources, infra helper classes, and in-memory persistence.

## Assumptions

- Balances and transaction history are requested for a specific account.
- New accounts start with a zero balance.
- Amounts are decimal values with no more than two fractional digits.
- Multicurrency is out of scope; all amounts are treated as one implicit currency.
- Withdrawals cannot make the account balance negative.
- Data is stored in memory and is reset when the application restarts.
- Concurrent writes to the same account are out of scope; the app does not add locking, synchronization, or version checks around the read-validate-update workflow.
- Authentication, authorization, logging, metrics, and durable persistence are intentionally out of scope.

## Requirements

- Java 17 or newer is required.

## Run

```bash
./gradlew run
```

The API starts on port `4567` by default. To use a different port:

```bash
PORT=8080 ./gradlew run
```

## API

### Create an account

```bash
curl -i -X POST http://localhost:4567/accounts
```

Example response:

```json
{
  "id": {
    "id": "8a4d9472-ff90-4b70-b665-49a02f2e7c86"
  },
  "balance": {
    "amount": 0.00
  },
  "transactions": []
}
```

### Record a deposit

```bash
curl -i -X POST http://localhost:4567/accounts/8a4d9472-ff90-4b70-b665-49a02f2e7c86/transactions \
  -H 'Content-Type: application/json' \
  -d '{"type":"DEPOSIT","amount":100.00}'
```

Example response:

```json
{
  "id": {
    "id": "3d318f90-cf00-435c-9b6e-b7dd364e9231"
  },
  "type": "DEPOSIT",
  "amount": {
    "amount": 100.00
  },
  "resultingBalance": {
    "amount": 100.00
  },
  "occurredAt": "2026-06-23T08:00:00Z"
}
```

### Record a withdrawal

```bash
curl -i -X POST http://localhost:4567/accounts/8a4d9472-ff90-4b70-b665-49a02f2e7c86/transactions \
  -H 'Content-Type: application/json' \
  -d '{"type":"WITHDRAWAL","amount":25.50}'
```

### View current balance

```bash
curl -X GET http://localhost:4567/accounts/8a4d9472-ff90-4b70-b665-49a02f2e7c86/balance
```

Example response:

```json
74.50
```

### View transaction history

```bash
curl -X GET http://localhost:4567/accounts/8a4d9472-ff90-4b70-b665-49a02f2e7c86/transactions
```

Example response:

```json
[
  {
    "id": {
      "id": "3d318f90-cf00-435c-9b6e-b7dd364e9231"
    },
    "type": "DEPOSIT",
    "amount": {
      "amount": 100.00
    },
    "resultingBalance": {
      "amount": 100.00
    },
    "occurredAt": "2026-06-23T08:00:00Z"
  },
  {
    "id": {
      "id": "d44b65fd-3c3a-47f5-a628-99b727534889"
    },
    "type": "WITHDRAWAL",
    "amount": {
      "amount": 25.50
    },
    "resultingBalance": {
      "amount": 74.50
    },
    "occurredAt": "2026-06-23T08:01:00Z"
  }
]
```

## Errors

Invalid requests return JSON with an `error` field.

```json
{"error":"Amount cannot overdraw account balance"}
```

Unknown accounts return `404`.

## Test

```bash
./gradlew test
```
