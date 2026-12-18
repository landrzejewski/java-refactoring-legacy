package pl.training.workshop.m9.s03_packages_to_modules.step2.inventory;

/** Wiersz stanu magazynowego. Publiczny i zmienny: każdy, kto go dostanie, może zmienić ilość. */
public class StockItem {
    private final String productId;
    private int quantity;

    public StockItem(String productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
