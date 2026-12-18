package pl.training.exercises.m3.ex02c_read_only_catalog.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex02c_read_only_catalog.Catalogs;

/** Rozwiązanie: promocja pracuje tylko na katalogach z typem {@link EditableCatalog}, bez {@code instanceof}. */
public final class Shop implements Catalogs {
    private final Map<String, CatalogView> catalogs = new LinkedHashMap<>();
    private final List<EditableCatalog> editable = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop() {
    }

    @Override
    public void addOwnCatalog(String name, Map<String, BigDecimal> prices) {
        OwnCatalog catalog = new OwnCatalog(name, prices);
        catalogs.put(name, catalog);
        editable.add(catalog);
    }

    @Override
    public void addPartnerFeed(String name, Map<String, BigDecimal> prices) {
        catalogs.put(name, new PartnerFeed(name, prices));
    }

    @Override
    public BigDecimal price(String catalog, String sku) {
        return catalogs.get(catalog).price(sku);
    }

    @Override
    public void discountAll(int percent) {
        BigDecimal factor = BigDecimal.valueOf(100 - percent).movePointLeft(2);
        for (EditableCatalog catalog : editable) {
            for (String sku : catalog.skus()) {
                catalog.changePrice(sku, catalog.price(sku).multiply(factor).setScale(2, RoundingMode.HALF_UP));
            }
        }
    }
}
