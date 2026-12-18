package pl.training.exercises.m7.ex09_catalog_negatives;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Poza kontraktem: kryteria strukturalne „Gotowe, gdy” z README, sprawdzane refleksją. */
@DisplayName("m7/ex09 solution")
final class SolutionTest extends CatalogContractTest {
    private static final String PACKAGE = "pl.training.exercises.m7.ex09_catalog_negatives.solution.";

    @Override
    protected CatalogOperations newCatalog() {
        return new pl.training.exercises.m7.ex09_catalog_negatives.solution.Catalog();
    }

    @Test
    @DisplayName("Product nie ma już metod ani pól o nazwach przeczących")
    void productHasNoNegativeNames() throws ClassNotFoundException {
        Class<?> product = Class.forName(PACKAGE + "Product");
        List<String> negative = names(product).stream().filter(name -> name.matches("(is)?[nN]ot[A-Z].*")).toList();
        assertEquals(List.of(), negative);
    }

    @Test
    @DisplayName("Invoice.isUnpaid() zostaje - „nieopłacona” to termin z dziedziny")
    void invoiceKeepsDomainNegative() throws ClassNotFoundException {
        assertTrue(names(Class.forName(PACKAGE + "Invoice")).contains("isUnpaid"));
    }

    private static List<String> names(Class<?> type) {
        var methods = Arrays.stream(type.getDeclaredMethods()).map(Method::getName);
        var fields = Arrays.stream(type.getDeclaredFields()).map(Field::getName);
        return java.util.stream.Stream.concat(methods, fields).toList();
    }
}
