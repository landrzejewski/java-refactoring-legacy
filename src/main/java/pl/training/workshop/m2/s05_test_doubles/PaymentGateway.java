package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;

/**
 * Bramka płatności - zależność NIEZARZĄDZANA: drugie obciążenie karty to dla klienta utrata pieniędzy, więc
 * liczba wywołań należy do kontraktu. Odmowa: {@link PaymentDeclinedException}. Nie zmieniaj.
 */
public interface PaymentGateway {
    void charge(String card, BigDecimal amount);
}
