package pl.training.workshop.m4.s07_encapsulate_field.step1;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Krok 1: metody dostępu {@code getX}/{@code setX} (⌃T → Encapsulate Fields, bez zmiany widoczności).
 * Klienci przechodzą na nie po jednym miejscu. Pola są jeszcze publiczne.
 *
 * <p>Przedrostek {@code get} nie jest przypadkowy: eksport działa jak Jackson i czyta publiczne metody
 * {@code getX()}. Metoda {@code balance()} usunęłaby klucz {@code balance} z JSON, gdy pole stanie się prywatne.
 */
public class GiftCard {
    public final String code;
    public BigDecimal balance;
    public Date expiresAt;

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
