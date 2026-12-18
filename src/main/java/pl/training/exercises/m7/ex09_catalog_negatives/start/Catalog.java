package pl.training.exercises.m7.ex09_catalog_negatives.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m7.ex09_catalog_negatives.CatalogOperations;

/** Katalog sklepu. Tu pracujesz. Nie zmieniaj tylko konstruktora bez parametrów - używają go testy. */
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
        return !products.get(sku).isNotAvailable();
    }

    @Override
    public List<String> outOfStock() {
        List<String> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.isNotAvailable()) {
                result.add(product.sku());
            }
        }
        return result;
    }

    @Override
    public BigDecimal price(String sku, int discountPercent) {
        Product product = products.get(sku);
        if (!product.isNotDiscountable() && discountPercent > 0) {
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
                + ",\"notDiscountable\":" + product.isNotDiscountable() + "}";
    }
}
