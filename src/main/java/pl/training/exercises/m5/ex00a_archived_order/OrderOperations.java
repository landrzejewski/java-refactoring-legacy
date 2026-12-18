package pl.training.exercises.m5.ex00a_archived_order;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: zamówienie widziane przez testy. Implementuje go klasa {@code Order} (a w start także każdy
 * jej podtyp). Nie zmieniaj go.
 *
 * <p>Kontrakt zamówienia: {@code addLine} zwiększa {@code total()} o kwotę pozycji; niewysłane zamówienie można
 * wysłać raz przez {@code ShippingService.ship(Order)}, potem {@code isShipped()} zwraca true.
 */
public interface OrderOperations {
    String number();

    BigDecimal total();

    boolean isShipped();

    void addLine(BigDecimal amount);
}
