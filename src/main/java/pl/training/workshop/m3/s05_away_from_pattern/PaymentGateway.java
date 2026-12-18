package pl.training.workshop.m3.s05_away_from_pattern;

import java.math.BigDecimal;

/**
 * Port bramki płatności. ZOSTAJE we wszystkich krokach: służy podstawieniu w teście i odwraca zależność
 * kasy od klienta HTTP operatora (DIP). To nie jest „interfejs z jedną implementacją do usunięcia”. Nie zmieniaj.
 */
public interface PaymentGateway {
    /** Zwraca identyfikator transakcji. Odmowa: {@link IllegalStateException} z powodem. */
    String charge(String orderId, BigDecimal amount);
}
