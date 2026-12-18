package pl.training.exercises.m7.ex09_catalog_negatives.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m7.ex09_catalog_negatives.CatalogOperations;

/**
 * Rozwiązanie: zaprzeczenia tylko w miejscu użycia. {@code Invoice.isUnpaid()} zostaje - „nieopłacona” to termin
 * z języka księgowości, a nie podwójne zaprzeczenie. Klucz {@code notDiscountable} w JSON też zostaje (format danych).
 */
public class Catalog implements CatalogOperations {
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final List<Invoice> invoices = new ArrayList<>();

    @Override
    public void addProduct(String sku, BigDecimal price, int stock, boolean notDiscountable) {
        products.put(sku, new Product(sku, price, stock, notDiscountable));
    }

    @Override
    public void addInvoice(String customerId, String number, boolean paid) {
        invoices.add(new Invoice(customerId, number, paid));
    }

    @Override
    public boolean canAddToCart(String sku) {
        return products.get(sku).isAvailable();
    }

    @Override
    public List<String> outOfStock() {
        List<String> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (!product.isAvailable()) {
                result.add(product.sku());
            }
        }
        return result;
    }

    @Override
    public BigDecimal price(String sku, int discountPercent) {
        Product product = products.get(sku);
        if (product.isDiscountable() && discountPercent > 0) {
            return product.price().multiply(BigDecimal.valueOf(100 - discountPercent))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return product.price();
    }

    @Override
    public boolean canPlaceOrder(String customerId) {
        for (Invoice invoice : invoices) {
            if (invoice.customerId().equals(customerId) && invoice.isUnpaid()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String productJson(String sku) {
        Product product = products.get(sku);
        return "{\"sku\":\"" + product.sku() + "\",\"price\":" + product.price() + ",\"stock\":" + product.stock()
                + ",\"notDiscountable\":" + !product.isDiscountable() + "}";
    }
}
