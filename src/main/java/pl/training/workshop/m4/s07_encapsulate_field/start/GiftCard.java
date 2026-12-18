package pl.training.workshop.m4.s07_encapsulate_field.start;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Start: karta podarunkowa z publicznymi polami. Każdy kod może zapisać dowolne saldo, a {@code Date} jest
 * modyfikowalna, więc datę ważności można zmienić także „od środka” obiektu daty.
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
}
