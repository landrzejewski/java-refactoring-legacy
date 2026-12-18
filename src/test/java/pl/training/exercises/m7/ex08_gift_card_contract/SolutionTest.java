package pl.training.exercises.m7.ex08_gift_card_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Nowy kontrakt. To już nie refaktoryzacja: każdy z tych testów opisuje świadomą zmianę zachowania, która
 * w projekcie trafia do osobnego commita.
 */
@DisplayName("m7/ex08 solution")
final class SolutionTest extends GiftCardContractTest {
    @Override
    protected GiftCardOperations newCard(String code, Money initialBalance) {
        return new pl.training.exercises.m7.ex08_gift_card_contract.solution.GiftCard(code, initialBalance);
    }

    @Test
    @DisplayName("ujemna kwota to błąd wywołującego: IllegalArgumentException, saldo bez zmian")
    void negativeAmountRejected() {
        GiftCardOperations card = card();
        var error = assertThrows(IllegalArgumentException.class, () -> card.charge(Money.pln("-20.00")));
        assertEquals("amount must be positive", error.getMessage());
        assertEquals(Money.pln("100.00"), card.balance());
    }

    /** Łapie warunek {@code signum() >= 0}. */
    @Test
    @DisplayName("kwota 0,00 też jest błędem wywołującego")
    void zeroAmountRejected() {
        GiftCardOperations card = card();
        assertThrows(IllegalArgumentException.class, () -> card.charge(Money.pln("0.00")));
        assertEquals(Money.pln("100.00"), card.balance());
    }

    @Test
    @DisplayName("kwota w innej walucie to błąd wywołującego")
    void otherCurrencyRejected() {
        GiftCardOperations card = card();
        var error = assertThrows(IllegalArgumentException.class, () -> card.charge(new Money(new BigDecimal("10.00"), "EUR")));
        assertEquals("currency must be PLN", error.getMessage());
        assertEquals(Money.pln("100.00"), card.balance());
    }

    /**
     * Łapie dwa naiwne ruchy: {@code require(amount <= balance)} (brak środków to nie błąd klienta) oraz
     * zmianę salda przed sprawdzeniem (saldo musi zostać 100,00).
     */
    @Test
    @DisplayName("za mało środków to przewidziany wynik: InsufficientFunds z saldem, saldo bez zmian")
    void insufficientFundsIsExpectedResult() {
        GiftCardOperations card = card();
        var result = assertThrows(InsufficientFunds.class, () -> card.charge(Money.pln("112.50")));
        assertEquals(Money.pln("100.00"), result.balance());
        assertEquals(Money.pln("112.50"), result.requested());
        assertEquals(Money.pln("100.00"), card.balance());
    }
}
