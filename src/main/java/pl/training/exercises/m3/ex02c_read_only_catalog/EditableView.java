package pl.training.exercises.m3.ex02c_read_only_catalog;

import java.math.BigDecimal;

/** Widok dla testu kontraktowego: podtyp oglądany przez typ bazowy z {@code changePrice}. Nie zmieniaj. */
public interface EditableView {
    String type();

    BigDecimal price(String sku);

    void changePrice(String sku, BigDecimal newPrice);
}
