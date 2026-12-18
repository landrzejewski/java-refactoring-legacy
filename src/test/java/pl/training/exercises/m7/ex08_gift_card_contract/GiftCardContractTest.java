package pl.training.exercises.m7.ex08_gift_card_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie dla poprawnych wywołań, wspólne dla start i solution. Błędne wywołania i brak środków mają różne
 * oczekiwania: {@code StartTest} przypina obecne zachowanie, {@code SolutionTest} opisuje nowy kontrakt.
 */
abstract class GiftCardContractTest {
    protected abstract GiftCardOperations newCard(String code, Money initialBalance);

    protected GiftCardOperations card() {
        return newCard("GC-100", Money.pln("100.00"));
    }

    @Test
    @DisplayName("zakup w granicach salda zmniejsza saldo o kwotę zakupu")
    void chargeWithinBalance() {
        GiftCardOperations card = card();
        card.charge(Money.pln("30.50"));
        assertEquals(Money.pln("69.50"), card.balance());
    }

    /** Łapie niezmiennik zapisany jako {@code signum() > 0} albo odmowę zapisaną jako {@code >= 0}. */
    @Test
    @DisplayName("wykorzystanie całego salda zostawia 0,00 i nie jest błędem")
    void chargeWholeBalance() {
        GiftCardOperations card = card();
        card.charge(Money.pln("100.00"));
        assertEquals(Money.pln("0.00"), card.balance());
    }

    @Test
    @DisplayName("kilka zakupów sumuje się")
    void severalCharges() {
        GiftCardOperations card = card();
        card.charge(Money.pln("19.99"));
        card.charge(Money.pln("0.01"));
        assertEquals(Money.pln("80.00"), card.balance());
    }
}
