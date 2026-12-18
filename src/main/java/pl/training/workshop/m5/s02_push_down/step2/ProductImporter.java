package pl.training.workshop.m5.s02_push_down.step2;

import pl.training.workshop.m5.s02_push_down.ProductRow;

/** Tworzy produkt z wiersza pliku importu. */
public class ProductImporter {
    public Product toProduct(ProductRow row) {
        Product product;
        switch (row.kind()) {
            case ELECTRONICS:
                Electronics electronics = new Electronics(row.name(), row.price());
                electronics.setWarrantyMonths(row.warrantyMonths()); // klient zna podklasę, nie potrzebuje instanceof
                product = electronics;
                break;
            case FOOD:
                product = new FoodProduct(row.name(), row.price());
                break;
            default:
                product = new GiftCardProduct(row.name(), row.price());
        }
        if (row.expiryDate() != null) {
            product.setExpiryDate(row.expiryDate());
        }
        return product;
    }
}
