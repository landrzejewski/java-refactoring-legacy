package pl.training.workshop.m5.s02_push_down;

import java.time.LocalDate;
import java.util.List;

/** Kontrakt sceny: katalog sklepu. Implementuje go {@code Catalog} (konstruktor bez parametrów - nie zmieniaj). */
public interface CatalogOperations {
    void importRows(List<ProductRow> rows);

    /** Produkty w kolejności importu. */
    List<ProductView> products();

    /** Lista katalogowa: {@code "<nazwa>: <cena> zł"} dla każdego produktu. */
    List<String> listing();

    /** Nazwy produktów przeterminowanych w danym dniu. */
    List<String> expiredOn(LocalDate today);
}
