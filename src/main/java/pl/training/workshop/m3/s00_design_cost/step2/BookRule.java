package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s00_design_cost.Category;

/** Stawka dla książek. Żeby ją tu znaleźć, trzeba przeczytać konfigurację i silnik. */
final class BookRule implements TaxRule {
    @Override
    public boolean matches(Category category) {
        return category == Category.BOOK;
    }

    @Override
    public BigDecimal rate() {
        return new BigDecimal("0.05");
    }
}
