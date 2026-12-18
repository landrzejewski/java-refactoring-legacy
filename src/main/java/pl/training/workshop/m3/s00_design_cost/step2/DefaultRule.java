package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s00_design_cost.Category;

/** Reguła domyślna. Działa tylko dlatego, że w konfiguracji ma najniższy priorytet - kolejność jest wiedzą. */
final class DefaultRule implements TaxRule {
    @Override
    public boolean matches(Category category) {
        return true;
    }

    @Override
    public BigDecimal rate() {
        return new BigDecimal("0.23");
    }
}
