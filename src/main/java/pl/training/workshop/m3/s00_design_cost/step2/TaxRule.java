package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s00_design_cost.Category;

/** Wtyczka silnika reguł. Wymaga publicznego konstruktora bez argumentów - ładuje ją refleksja. */
interface TaxRule {
    boolean matches(Category category);

    BigDecimal rate();
}
