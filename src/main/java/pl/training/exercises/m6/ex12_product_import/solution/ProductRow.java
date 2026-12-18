package pl.training.exercises.m6.ex12_product_import.solution;

import java.math.BigDecimal;

/** Jeden rekord pliku po sparsowaniu, przed walidacją. */
record ProductRow(String sku, String name, BigDecimal price) {
}
