package pl.training.workshop.m5.s01_pull_up;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Kontrakt sceny: płatność widziana przez testy. Implementuje go klasa bazowa {@code Payment} każdego wariantu,
 * więc testy wołają każdą płatność przez typ bazowy. Nie zmieniaj go.
 */
public interface PaymentView {
    /** Numer kolejny w obrębie rodzaju płatności, np. {@code KARTA/2}. */
    String number();

    BigDecimal total();

    String describe();

    Instant createdAt();
}
