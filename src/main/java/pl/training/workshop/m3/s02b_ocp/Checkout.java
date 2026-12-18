package pl.training.workshop.m3.s02b_ocp;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Kontrakt sceny: trzy operacje kasy dla metody płatności podanej nazwą. Nie zmieniaj.
 *
 * <ul>
 *   <li>{@code card}: opłata 1.5% (HALF_UP do grosza), waluty PLN, EUR, USD, referencja {@code CARD-<zamówienie>}.</li>
 *   <li>{@code transfer}: opłata 1.00 zł, tylko PLN, referencja {@code TR/<zamówienie>}.</li>
 * </ul>
 * Nieznana metoda: {@code IllegalArgumentException("unknown payment method: <nazwa>")} w każdej operacji.
 */
public interface Checkout {
    BigDecimal fee(String method, BigDecimal amount);

    boolean supports(String method, Currency currency);

    /** @throws IllegalArgumentException {@code "<metoda> does not support <waluta>"} */
    Receipt pay(String method, String orderId, BigDecimal amount, Currency currency);
}
