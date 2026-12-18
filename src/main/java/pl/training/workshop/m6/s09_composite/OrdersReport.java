package pl.training.workshop.m6.s09_composite;

import java.util.List;

/**
 * Kontrakt sceny: eksport zamówień do XML dla systemu magazynowego.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code OrdersXmlReport} w pakietach wariantów.
 */
public interface OrdersReport {
    String render(List<Order> orders);
}
