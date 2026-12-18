package pl.training.workshop.m5.s02_push_down.start;

import pl.training.workshop.m5.s02_push_down.ProductRow;

/** Tworzy produkt z wiersza pliku importu. */
public class ProductImporter {
    public Product toProduct(ProductRow row) {
        Product product;
        switch (row.kind()) {
            case ELECTRONICS:
                product = new Electronics(row.name(), row.price());
                break;
            case FOOD:
                product = new FoodProduct(row.name(), row.price());
                break;
            default:
                product = new GiftCardProduct(row.name(), row.price());
        }
        if (product instanceof Electronics) {
            product.setWarrantyMonths(row.warrantyMonths()); // wywołanie przez typ bazowy Product
        }
        if (row.expiryDate() != null) {
            product.setExpiryDate(row.expiryDate());
        }
        return product;
    }
}
