package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.math.BigDecimal;

/** Pozycja koszyka: cena jednostkowa brutto i waga jednej sztuki w gramach. */
public record CartLine(String sku, int quantity, BigDecimal unitPrice, int weightGrams) {
}
