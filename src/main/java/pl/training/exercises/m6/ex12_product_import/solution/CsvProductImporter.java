package pl.training.exercises.m6.ex12_product_import.solution;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import pl.training.exercises.m6.ex12_product_import.ProductStore;

/** CSV hurtowni: {@code sku;name;price}, pierwsza linia to nagłówek, pola przycinane. */
public class CsvProductImporter extends ProductImporter {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvProductImporter(ProductStore store) {
        super(store);
    }

    @Override
    protected List<String> records(String content) {
        return Arrays.stream(content.split("\n")).skip(1).map(String::trim).filter(line -> !line.isEmpty()).toList();
    }

    @Override
    protected Optional<ProductRow> parse(String record) {
        String[] cols = record.split(";");
        if (cols.length != 3) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ProductRow(cols[0].trim(), cols[1].trim(), new BigDecimal(cols[2].trim())));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
