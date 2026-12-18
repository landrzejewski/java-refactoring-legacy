package pl.training.workshop.m9.s03_packages_to_modules.step4.inventory;

/** Wiersz stanu magazynowego - wnętrze modułu. Na zewnątrz wychodzi tylko niezmienny {@link StockLevel}. */
class StockItem {
    private final String productId;
    private int quantity;

    StockItem(String productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    String getProductId() {
        return productId;
    }

    int getQuantity() {
        return quantity;
    }

    void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
