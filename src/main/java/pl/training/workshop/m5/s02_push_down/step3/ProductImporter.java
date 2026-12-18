package pl.training.workshop.m5.s02_push_down.step3;

import pl.training.workshop.m5.s02_push_down.ProductRow;

/** Tworzy produkt z wiersza pliku importu. Każde ustawienie pola wariantu idzie przez typ podklasy. */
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
                product = toFood(row);
                break;
            default:
                product = new GiftCardProduct(row.name(), row.price());
        }
        return product;
    }

    /** Krok 3: klient raportu potrzebuje typu {@code FoodProduct}, więc importer go zwraca. */
    public FoodProduct toFood(ProductRow row) {
        FoodProduct food = new FoodProduct(row.name(), row.price());
        food.setExpiryDate(row.expiryDate());
        return food;
    }
}
