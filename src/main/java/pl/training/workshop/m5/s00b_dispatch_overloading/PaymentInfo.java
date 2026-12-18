package pl.training.workshop.m5.s00b_dispatch_overloading;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: płatność widziana przez testy. Implementuje go klasa bazowa {@code Payment} każdego wariantu,
 * więc testy wołają każdą płatność przez typ bazowy. Nie zmieniaj go.
 */
public interface PaymentInfo {
    String id();

    BigDecimal amount();

    /** Opis opłaty pokazywany klientowi na potwierdzeniu. */
    String feeDescription();
}
