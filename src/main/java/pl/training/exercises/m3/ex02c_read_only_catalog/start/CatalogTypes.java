package pl.training.exercises.m3.ex02c_read_only_catalog.start;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex02c_read_only_catalog.EditableView;

/**
 * Podtypy typu bazowego z {@code changePrice} - wejście testu kontraktowego. Nowy podtyp dopisz tutaj.
 * Punkt wejścia używany przez testy - nie zmieniaj sygnatury.
 */
public final class CatalogTypes {

    private CatalogTypes() {
    }

    public static List<EditableView> editableSubtypes(Map<String, BigDecimal> prices) {
        List<Catalog> subtypes = List.of(new Catalog("own", prices), new ReadOnlyCatalog("partner", prices));
        return subtypes.stream().map(CatalogTypes::view).toList();
    }

    private static EditableView view(Catalog catalog) {
        return new EditableView() {
            @Override
            public String type() {
                return catalog.getClass().getSimpleName();
            }

            @Override
            public BigDecimal price(String sku) {
                return catalog.price(sku);
            }

            @Override
            public void changePrice(String sku, BigDecimal newPrice) {
                catalog.changePrice(sku, newPrice);
            }
        };
    }
}
