package pl.training.workshop.m3.s03_cohesion_coupling;

import java.math.BigDecimal;

/** Zamówienie jednej pozycji: region klienta, produkt, liczba sztuk, cena i status stałego klienta. Nie zmieniaj. */
public record Order(String id, String region, String sku, int quantity, BigDecimal unitPrice, boolean loyalCustomer) {
}
