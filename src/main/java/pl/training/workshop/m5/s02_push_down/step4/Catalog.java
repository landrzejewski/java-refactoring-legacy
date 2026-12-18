package pl.training.workshop.m5.s02_push_down.step4;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s02_push_down.CatalogOperations;
import pl.training.workshop.m5.s02_push_down.ProductKind;
import pl.training.workshop.m5.s02_push_down.ProductRow;
import pl.training.workshop.m5.s02_push_down.ProductView;

/** Katalog sklepu: import, lista katalogowa i raport przeterminowanych produktów. */
public class Catalog implements CatalogOperations {
    private final List<Product> products = new ArrayList<>();
    private final List<FoodProduct> foods = new ArrayList<>();
    private final ProductImporter importer = new ProductImporter();
    private final ExpiryReport expiryReport = new ExpiryReport();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Catalog() {
    }

    @Override
    public void importRows(List<ProductRow> rows) {
        for (ProductRow row : rows) {
            if (row.kind() == ProductKind.FOOD) {
                FoodProduct food = importer.toFood(row); // raport potrzebuje typu podklasy
                foods.add(food);
                products.add(food);
            } else {
                products.add(importer.toProduct(row));
            }
        }
    }

    @Override
    public List<ProductView> products() {
        return List.copyOf(products);
    }

    @Override
    public List<String> listing() {
        List<String> lines = new ArrayList<>();
        for (Product product : products) {
            lines.add(product.name() + ": " + product.price() + " zł");
        }
        return lines;
    }

    @Override
    public List<String> expiredOn(LocalDate today) {
        return expiryReport.expiredNames(foods, today);
    }
}
