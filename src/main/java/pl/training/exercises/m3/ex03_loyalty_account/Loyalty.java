package pl.training.exercises.m3.ex03_loyalty_account;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: program lojalnościowy. Nie zmieniaj.
 *
 * <ul>
 *   <li>Punkty wymienia kasa (1 pkt = 0.10 zł rabatu) i infolinia (bon). Saldo nie może spaść poniżej zera:
 *       {@link NotEnoughPoints}, saldo bez zmian.</li>
 *   <li>Raport tekstowy: linie {@code "<klient>: <punkty> pkt"}; raport CSV: nagłówek {@code customer;points}
 *       i linie {@code "<klient>;<punkty>"}. Klienci w kolejności założenia konta.</li>
 * </ul>
 */
public interface Loyalty {
    void open(String customerId, int points);

    /** Kasa: wymiana punktów na rabat. Zwraca wartość rabatu. */
    BigDecimal redeemAtCheckout(String customerId, int points);

    /** Infolinia: wymiana punktów na bon. */
    void redeemAtHotline(String customerId, int points);

    int points(String customerId);

    String textReport();

    String csvReport();
}
