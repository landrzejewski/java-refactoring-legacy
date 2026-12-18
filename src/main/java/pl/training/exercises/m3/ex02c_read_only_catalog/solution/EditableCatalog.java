package pl.training.exercises.m3.ex02c_read_only_catalog.solution;

import java.math.BigDecimal;

/**
 * Zdolność „sklep może zmieniać ceny”. Kontrakt {@code changePrice}: warunek wstępny - znany SKU i cena
 * dodatnia; warunek końcowy - {@code price(sku)} zwraca nową cenę. Każda implementacja przechodzi test
 * kontraktowy.
 */
public interface EditableCatalog extends CatalogView {
    void changePrice(String sku, BigDecimal newPrice);
}
