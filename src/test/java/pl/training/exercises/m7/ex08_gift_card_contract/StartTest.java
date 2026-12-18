package pl.training.exercises.m7.ex08_gift_card_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Dodatkowe testy przypinają obecne, złe zachowanie start. W solution świadomie się zmienia. */
@DisplayName("m7/ex08 start")
final class StartTest extends GiftCardContractTest {
    @Override
    protected GiftCardOperations newCard(String code, Money initialBalance) {
        return new pl.training.exercises.m7.ex08_gift_card_contract.start.GiftCard(code, initialBalance);
    }

    @Test
    @DisplayName("przypięte: ujemna kwota po cichu doładowuje kartę")
    void negativeAmountTopsUp() {
        GiftCardOperations card = card();
        card.charge(Money.pln("-20.00"));
        assertEquals(Money.pln("120.00"), card.balance());
    }

    @Test
    @DisplayName("przypięte: za mało środków rzuca IllegalStateException po zmianie salda")
    void overdraftCorruptsBalance() {
        GiftCardOperations card = card();
        assertThrows(IllegalStateException.class, () -> card.charge(Money.pln("112.50")));
        assertEquals(Money.pln("-12.50"), card.balance());
    }

    @Test
    @DisplayName("przypięte: kwota w EUR jest odejmowana jak złotówki")
    void otherCurrencyIgnored() {
        GiftCardOperations card = card();
        card.charge(new Money(new BigDecimal("10.00"), "EUR"));
        assertEquals(Money.pln("90.00"), card.balance());
    }
}
