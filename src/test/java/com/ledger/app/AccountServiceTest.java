package com.ledger.app;

import com.ledger.domain.AccountId;
import com.ledger.domain.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

import static com.ledger.domain.TransactionType.DEPOSIT;
import static com.ledger.domain.TransactionType.WITHDRAWAL;
import static java.math.BigDecimal.ZERO;
import static java.time.ZoneOffset.UTC;
import static java.util.UUID.randomUUID;
import static org.assertj.core.api.Assertions.*;

class AccountServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-06-23T08:00:00Z"), UTC);

    private final AccountService accountService = new AccountService(new InMemoryAccountRepository(), clock);

    @Test
    void opensAccountWithZeroBalanceAndNoTransactions() {
        //when
        var account = accountService.openAccount();

        //then
        assertThat(account.balance().amount()).isEqualByComparingTo(ZERO);
        assertThat(account.transactions()).isEmpty();
    }

    @Test
    void recordsDepositAndUpdatesBalance() {
        //given
        var account = accountService.openAccount();
        var amount = new Money(new BigDecimal("10.00"));

        //when
        var transaction = accountService.createTransaction(account.id(), DEPOSIT, amount.amount());

        //then
        assertThat(transaction.type()).isEqualTo(DEPOSIT);
        assertThat(transaction.amount()).isEqualTo(amount);
        assertThat(transaction.resultingBalance()).isEqualTo(amount);
        assertThat(transaction.occurredAt()).isEqualTo(clock.instant());
        assertThat(accountService.currentBalance(account.id())).isEqualTo(amount.amount());
    }

    @Test
    void recordsWithdrawalAndUpdatesBalance() {
        //given
        var account = accountService.openAccount();
        accountService.createTransaction(account.id(), DEPOSIT, new BigDecimal("10.00"));
        var amount = new Money(new BigDecimal("3.25"));

        //when
        var transaction = accountService.createTransaction(account.id(), WITHDRAWAL, amount.amount());

        //then
        var balance = new Money(new BigDecimal("6.75"));
        assertThat(transaction.type()).isEqualTo(WITHDRAWAL);
        assertThat(transaction.amount()).isEqualTo(amount);
        assertThat(transaction.resultingBalance()).isEqualTo(balance);
        assertThat(accountService.currentBalance(account.id())).isEqualByComparingTo(balance.amount());
    }

    @Test
    void returnsTransactionHistoryInRecordedOrder() {
        //given
        var account = accountService.openAccount();
        var depositAmount = new Money(new BigDecimal("10.00"));
        var withdrawalAmount = new Money(new BigDecimal("3.25"));

        //when
        accountService.createTransaction(account.id(), DEPOSIT, depositAmount.amount());
        accountService.createTransaction(account.id(), WITHDRAWAL, withdrawalAmount.amount());

        //then
        assertThat(accountService.transactionHistory(account.id()))
                .extracting("type", "amount", "resultingBalance")
                .containsExactly(
                        tuple(DEPOSIT, depositAmount, new Money(new BigDecimal("10.00"))),
                        tuple(WITHDRAWAL, withdrawalAmount, new Money(new BigDecimal("6.75")))
                );
    }

    @Test
    void rejectsWithdrawalThatWouldOverdrawAccount() {
        //given
        var account = accountService.openAccount();

        //when
        //then
        assertThatThrownBy(() -> accountService.createTransaction(account.id(), WITHDRAWAL, new BigDecimal("0.01")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amount cannot overdraw account balance");
    }

    @Test
    void rejectsTransactionsForUnknownAccount() {
        //given
        var unknownAccountId = new AccountId(randomUUID());

        //when
        //then
        assertThatThrownBy(() -> accountService.createTransaction(unknownAccountId, DEPOSIT, new BigDecimal("10.00")))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessage("Account not found: " + unknownAccountId);
    }
}
