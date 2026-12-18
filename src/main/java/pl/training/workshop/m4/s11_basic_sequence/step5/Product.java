package pl.training.workshop.m4.s11_basic_sequence.step5;

import java.math.BigDecimal;

/**
 * Krok 5: produkt dostał reguły, które używały wyłącznie jego danych: cenę pozycji i próg niskiego stanu
 * (razem ze stałą). Pola są jeszcze dostępne z zewnątrz - to zmieni krok 6.
 */
class Product {
    private static final int LOW_STOCK_LEVEL = 5;

    final String sku;
    final String name;
    final BigDecimal price;
    int stock;

    Product(String sku, String name, BigDecimal price, int stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    BigDecimal priceFor(int quantity) {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    boolean isLowStock() {
        return stock < LOW_STOCK_LEVEL;
    }
}
