package pl.training.exercises.m5.ex05_stock_availability.solution;

/**
 * Rozwiązanie: interfejs roli - to, czego rezerwacje potrzebują od magazynu, i nic więcej.
 *
 * <p>Kontrakt (sprawdzany testem kontraktowym dla magazynu i dla fake'a): {@code available} nieznanego SKU to 0;
 * {@code reserve} zmniejsza {@code available} o podaną ilość; przy braku towaru rzuca
 * {@code IllegalStateException("insufficient stock for <sku>")} i niczego nie zmienia.
 */
public interface StockAvailability {
    int available(String sku);

    void reserve(String orderId, String sku, int quantity);

    /** Metoda {@code default} korzysta wyłącznie z operacji interfejsu, więc jest poprawna dla każdej implementacji. */
    default boolean hasAtLeast(String sku, int quantity) {
        return available(sku) >= quantity;
    }
}
