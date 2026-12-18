package pl.training.workshop.m3.s03_cohesion_coupling.start;

/**
 * Pozycja magazynowa z parą get/set: niczego nie ukrywa. Reguła „stan nie może być ujemny” żyje u klientów,
 * którzy zapisują ją różnie albo wcale (slajd 3.3 „Hermetyzacja i niezmienniki obiektu”).
 */
class StockItem {
    private final String sku;
    private int available;

    StockItem(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    String getSku() {
        return sku;
    }

    int getAvailable() {
        return available;
    }

    void setAvailable(int available) {
        this.available = available;
    }
}
