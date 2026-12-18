package pl.training.workshop.m4.s07_encapsulate_field.step2;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Krok 2: pola prywatne. Kompilator wskazałby każde pominięte bezpośrednie odwołanie.
 *
 * <p>Para {@code getBalance}/{@code setBalance} jeszcze niczego nie chroni: klient nadal ustawia dowolne
 * saldo, tylko przez metodę. Format JSON się nie zmienił, bo eksport czyta teraz metody {@code getX()}.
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

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }
}
