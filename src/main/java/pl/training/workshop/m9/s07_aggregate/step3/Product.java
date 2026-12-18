package pl.training.workshop.m9.s07_aggregate.step3;

/** Produkt katalogu: tylko to, czego potrzebuje sprzedaż. Stan magazynowy jest osobnym agregatem ({@link Inventory}). */
class Product {
    private final String sku;
    private final Money price;

    Product(String sku, Money price) {
        this.sku = sku;
        this.price = price;
    }

    String getSku() {
        return sku;
    }

    Money getPrice() {
        return price;
    }
}
