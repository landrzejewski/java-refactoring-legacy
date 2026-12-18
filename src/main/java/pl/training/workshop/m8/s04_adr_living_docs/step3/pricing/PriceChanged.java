package pl.training.workshop.m8.s04_adr_living_docs.step3.pricing;

import java.math.BigDecimal;

/** Zdarzenie cennika: cena produktu się zmieniła. Część publicznego API modułu {@code pricing}. */
public record PriceChanged(String sku, BigDecimal oldPrice, BigDecimal newPrice) {
}
