package pl.training.exercises.m7.ex04_free_shipping_rule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m7/ex04 solution")
final class SolutionTest extends FreeShippingContractTest {
    @Override
    protected CartView cart() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.solution.CartPreview();
    }

    @Override
    protected CheckoutView checkout() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.solution.CheckoutSummary();
    }

    @Override
    protected InvoiceView invoice() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.solution.InvoiceDraft();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m7.ex04_free_shipping_rule.solution";
    }

    @Test
    @DisplayName("próg 200 zł występuje w kodzie dokładnie raz")
    void thresholdHasSingleRepresentation() {
        long files = Sources.javaFiles(variantPackage()).stream()
                .filter(file -> Sources.read(file).contains("\"200"))
                .count();
        assertEquals(1, files);
    }
}
