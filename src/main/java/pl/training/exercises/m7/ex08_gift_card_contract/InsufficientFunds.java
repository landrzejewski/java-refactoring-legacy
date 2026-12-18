package pl.training.exercises.m7.ex08_gift_card_contract;

/**
 * Przewidziany wynik: na karcie jest za mało środków. Klient nie zna salda, dopóki nie spróbuje zapłacić, więc to
 * nie jest naruszenie kontraktu, tylko wynik dziedzinowy. Typ jest gotowy, użyj go w rozwiązaniu. Nie zmieniaj.
 */
public class InsufficientFunds extends RuntimeException {
    private final Money balance;
    private final Money requested;

    public InsufficientFunds(String cardCode, Money balance, Money requested) {
        super("gift card " + cardCode + ": balance " + balance.amount() + ", requested " + requested.amount());
        this.balance = balance;
        this.requested = requested;
    }

    public Money balance() {
        return balance;
    }

    public Money requested() {
        return requested;
    }
}
