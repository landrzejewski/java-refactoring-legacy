package pl.training.workshop.m8.s04_adr_living_docs;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: zarządzanie cenami i subskrypcjami alertów cenowych. Nie zmieniaj.
 * Punkt wejścia wariantu: {@code PriceAlertsApp.create(MailOutbox outbox)}.
 */
public interface PriceAdmin {
    void addProduct(String sku, BigDecimal price);

    void subscribe(String sku, String email);

    void changePrice(String sku, BigDecimal newPrice);

    BigDecimal price(String sku);
}
