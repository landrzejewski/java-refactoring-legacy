package pl.training.workshop.m2.s07_characterization;

import java.math.BigDecimal;

/** Kontrakt sceny: cena pozycji zamówienia. Implementują go stary {@code LegacyPricing} i nowy {@code Pricing}. Nie zmieniaj. */
public interface PriceCalculation {
    BigDecimal total(Item... items);
}
