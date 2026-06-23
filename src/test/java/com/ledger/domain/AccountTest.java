package com.ledger.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static com.ledger.domain.Account.account;
import static com.ledger.domain.Money.zero;
import static com.ledger.domain.TransactionType.DEPOSIT;
import static com.ledger.domain.TransactionType.WITHDRAWAL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private final Instant now = Instant.parse("2026-06-23T08:00:00Z");

    @Test
    void depositsIncreaseBalanceAndRecordTransaction() {
        //given
        var account = account();
        var depositAmount = money("25.50");

        //when
        var result = account.addTransaction(DEPOSIT, depositAmount, now);

        //then
        var updatedAccount = result.account();
        var transaction = result.transaction();
        assertThat(transaction.type()).isEqualTo(DEPOSIT);
        assertThat(transaction.amount()).isEqualTo(depositAmount);
        assertThat(transaction.resultingBalance()).isEqualTo(depositAmount);
        assertThat(transaction.occurredAt()).isEqualTo(now);
        assertThat(updatedAccount.balance()).isEqualTo(depositAmount);
        assertThat(updatedAccount.transactions()).containsExactly(transaction);
    }

    @Test
    void withdrawalsDecreaseBalanceAndRecordTransaction() {
        //given
        var account = account()
                .addTransaction(DEPOSIT, money("100.00"), now)
                .account();
        var withdrawalAmount = money("40.25");

        //when
        var result = account.addTransaction(WITHDRAWAL, withdrawalAmount, now);

        //then
        var updatedAccount = result.account();
        var transaction = result.transaction();
        var resultingBalance = money("59.75");
        assertThat(transaction.type()).isEqualTo(WITHDRAWAL);
        assertThat(transaction.amount()).isEqualTo(withdrawalAmount);
        assertThat(transaction.resultingBalance()).isEqualTo(resultingBalance);
        assertThat(transaction.occurredAt()).isEqualTo(now);
        assertThat(updatedAccount.balance()).isEqualTo(resultingBalance);
        assertThat(updatedAccount.transactions())
                .extracting(Transaction::type)
                .containsExactly(DEPOSIT, WITHDRAWAL);
    }

    @Test
    void withdrawalsCannotOverdrawAccount() {
        //given
        var account = account();
        var withdrawalAmount = money("0.01");

        //when
        //then
        assertThatThrownBy(() -> account.addTransaction(WITHDRAWAL, withdrawalAmount, now))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amount cannot overdraw account balance");
    }

    @Test
    void transactionAmountMustBePositive() {
        //given
        var account = account();

        //when
        //then
        assertThatThrownBy(() -> account.addTransaction(DEPOSIT, zero(), now))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amount must be positive");
    }

    private Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }
}
