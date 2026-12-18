package pl.training.workshop.m9.s07_aggregate.step2;

/**
 * Produkt katalogu razem ze stanem magazynowym. Pozycja zamówienia zna go już tylko z identyfikatora,
 * ale usługi nadal zmieniają stan magazynu w tej samej metodzie co zamówienie - rozdziela je krok 3.
 */
class Product {
    private final String sku;
    private final Money price;
    private int stock;

    Product(String sku, Money price, int stock) {
        this.sku = sku;
        this.price = price;
        this.stock = stock;
    }

    String getSku() {
        return sku;
    }

    Money getPrice() {
        return price;
    }

    int getStock() {
        return stock;
    }

    void setStock(int stock) {
        this.stock = stock;
    }
}
