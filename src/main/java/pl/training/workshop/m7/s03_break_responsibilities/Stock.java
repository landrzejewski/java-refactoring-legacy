package pl.training.workshop.m7.s03_break_responsibilities;

/** Stany magazynowe. {@code reserve} rzuca {@code IllegalStateException}, gdy towaru brakuje. Nie zmieniaj. */
public interface Stock {
    void reserve(String sku, int quantity);

    void release(String sku, int quantity);
}
