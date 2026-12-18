package pl.training.workshop.m4.s07_encapsulate_field.step3;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Krok 3: operacje dziedziny {@code redeem} i {@code refund} zamiast {@code setBalance} (Remove Setting Method).
 * Klient wydaje polecenie, a karta sama liczy nowe saldo (Tell, Don't Ask).
 *
 * <p>Reguł celowo NIE dodajemy. Wydanie ponad saldo nadal przechodzi i daje saldo ujemne, tak jak w start.
 * Odrzucenie takiej płatności zmienia zachowanie, więc to osobna zmiana z własnym testem.
 * Nieużywane {@code setExpiresAt} też zniknęło.
 */
public class GiftCard {
    private final String code;
    private BigDecimal balance;
    private Date expiresAt;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public GiftCard(String code, BigDecimal balance, Date expiresAt) {
        this.code = code;
        this.balance = balance;
        this.expiresAt = expiresAt;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /** Płatność kartą. Zwraca saldo po płatności. */
    public BigDecimal redeem(BigDecimal amount) {
        balance = balance.subtract(amount);
        return balance;
    }

    /** Zwrot na kartę. Zwraca saldo po zwrocie. */
    public BigDecimal refund(BigDecimal amount) {
        balance = balance.add(amount);
        return balance;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }
}
