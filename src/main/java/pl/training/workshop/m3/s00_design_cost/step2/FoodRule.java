package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s00_design_cost.Category;

final class FoodRule implements TaxRule {
    @Override
    public boolean matches(Category category) {
        return category == Category.FOOD;
    }

    @Override
    public BigDecimal rate() {
        return new BigDecimal("0.08");
    }
}
