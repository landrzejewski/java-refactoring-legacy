package pl.training.workshop.m9.s07_aggregate.step1;

/**
 * Produkt katalogu razem ze stanem magazynowym. Pozycja zamówienia trzyma referencję do tego obiektu,
 * więc graf zamówienia sięga aż do magazynu: kto ma zamówienie, ten może zmienić stan produktu.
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
