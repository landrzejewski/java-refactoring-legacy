package pl.training.exercises.m1.ex03_free_shipping_debt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;
import pl.training.workshop.m1.s03_debt_register.register.DebtItem;

@DisplayName("m1/ex03 solution")
final class SolutionTest extends FreeShippingContractTest {
    @Override
    protected ShippingBanner banner() {
        return new pl.training.exercises.m1.ex03_free_shipping_debt.solution.CartBanner();
    }

    @Override
    protected ShippingCost checkout() {
        return new pl.training.exercises.m1.ex03_free_shipping_debt.solution.CheckoutShipping();
    }

    @Override
    protected DebtItem debtItem() {
        return pl.training.exercises.m1.ex03_free_shipping_debt.solution.FreeShippingDebt.item();
    }

    @Test
    @DisplayName("liczba 200 występuje tylko w FreeShippingThreshold")
    void thresholdLivesInOnePlace() {
        List<String> files = Sources.javaFiles("pl.training.exercises.m1.ex03_free_shipping_debt.solution").stream()
                .filter(file -> Sources.read(file).contains("\"200"))
                .map(Path::getFileName).map(Path::toString).toList();
        assertEquals(List.of("FreeShippingThreshold.java"), files);
    }
}
