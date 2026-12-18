package pl.training.workshop.m3.s02a_srp;

import java.math.BigDecimal;

/** Zamówienie w raporcie: produkt, kwota razem z dostawą i koszt dostawy. Kontrakt - nie zmieniaj. */
public record Order(String id, String product, BigDecimal total, BigDecimal shippingCost) {
}
