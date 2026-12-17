package pl.training.exercises.m9.ex01_store_modules.solution.catalog;

import java.math.BigDecimal;

/** To, co katalog publikuje innym modułom: dane do sprzedaży, bez dostępu do encji. */
public record ProductOffer(String sku, String name, BigDecimal price, int available) {
}
