package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.math.BigDecimal;

/** Wycena koszyka pokazywana klientowi: wartość towarów, koszt dostawy i suma. */
public record Quote(BigDecimal items, BigDecimal shipping, BigDecimal total) {
}
