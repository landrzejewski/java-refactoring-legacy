package pl.training.workshop.m3.s02e_dip.step2.ordering;

import java.math.BigDecimal;

/**
 * Abstrakcja należy do reguł (slajd 3.2 „DIP”): leży w pakiecie {@code ordering}, jest nazwana ich językiem
 * i opisuje ich potrzebę. Klasa techniczna ją implementuje - zależność w kodzie źródłowym biegnie od
 * {@code infrastructure} do {@code ordering}, choć wywołanie biegnie w drugą stronę.
 */
public interface PaymentGateway {
    PaymentResult charge(String customerId, BigDecimal amount);
}
