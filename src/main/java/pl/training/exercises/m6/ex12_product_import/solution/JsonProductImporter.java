package pl.training.exercises.m6.ex12_product_import.solution;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.training.exercises.m6.ex12_product_import.ProductStore;

/** JSON Lines marketplace'u: jeden obiekt w linii, bez nagłówka. Nazwa NIE jest przycinana (jak w start). */
public class JsonProductImporter extends ProductImporter {
    private static final Pattern RECORD =
            Pattern.compile("\\{\"sku\":\"([^\"]*)\",\"name\":\"([^\"]*)\",\"price\":\"([^\"]*)\"}");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public JsonProductImporter(ProductStore store) {
        super(store);
    }

    @Override
    protected List<String> records(String content) {
        return Arrays.stream(content.split("\n")).filter(line -> !line.isBlank()).map(String::trim).toList();
    }

    @Override
    protected Optional<ProductRow> parse(String record) {
        Matcher m = RECORD.matcher(record);
        if (!m.matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ProductRow(m.group(1), m.group(2), new BigDecimal(m.group(3))));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** Do decyzji właściciela reguły: marketplace wystawia gratisy z ceną 0? Do tego czasu bez zmian. */
    @Override
    protected boolean allowsFreeProducts() {
        return true;
    }
}
