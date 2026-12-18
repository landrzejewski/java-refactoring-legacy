package pl.training.exercises.m7.ex08_gift_card_contract.start;

import pl.training.exercises.m7.ex08_gift_card_contract.GiftCardOperations;
import pl.training.exercises.m7.ex08_gift_card_contract.Money;

/**
 * Karta podarunkowa sklepu. Tu pracujesz. Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 *
 * <p>Zgłoszenia z obsługi klienta: „klient doładował kartę zwrotem z ujemną kwotą”, „karta ma saldo -12,50 zł”,
 * „zapłacono w EUR kartą w złotych i nikt tego nie zauważył”.
 */
public class GiftCard implements GiftCardOperations {
    private final String code;
    private Money balance;

    public GiftCard(String code, Money initialBalance) {
        this.code = code;
        this.balance = initialBalance;
    }

    @Override
    public void charge(Money amount) {
        balance = new Money(balance.amount().subtract(amount.amount()), balance.currency());
        if (balance.amount().signum() < 0) {
            throw new IllegalStateException("gift card " + code + " overdrawn");
        }
    }

    @Override
    public Money balance() {
        return balance;
    }
}
