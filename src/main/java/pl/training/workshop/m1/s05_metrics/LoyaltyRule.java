package pl.training.workshop.m1.s05_metrics;

/** Kontrakt sceny: punkty lojalnościowe za zamówienie. Nie zmieniaj go. */
public interface LoyaltyRule {
    int loyaltyPoints(Order order);
}
