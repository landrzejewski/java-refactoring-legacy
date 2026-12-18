package pl.training.exercises.m6.ex12_product_import;

import java.math.BigDecimal;

/** Katalog produktów: dodaje produkt albo nadpisuje istniejący o tym samym SKU. Kontrakt - nie zmieniaj. */
public interface ProductStore {
    void upsert(String sku, String name, BigDecimal price);
}
