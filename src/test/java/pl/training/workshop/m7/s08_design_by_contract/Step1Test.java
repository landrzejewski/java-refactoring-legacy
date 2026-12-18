package pl.training.workshop.m7.s08_design_by_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m7.s08_design_by_contract.step1.Contracts;

/** Krok 1 dodaje tylko pomocnika - poza kontraktem sprawdzamy, że typ wyjątku wskazuje winną stronę. */
@DisplayName("m7/s08 step1")
final class Step1Test extends StockContractTest {
    @Override
    protected Stock newItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step1.StockItem(sku, available);
    }

    @Override
    protected PreorderStock newPreorderItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step1.PreorderStockItem(sku, available);
    }

    @Test
    @DisplayName("require zgłasza IllegalArgumentException - zawinił klient")
    void requireBlamesCaller() {
        var error = assertThrows(IllegalArgumentException.class, () -> Contracts.require(false, "quantity must be positive"));
        assertEquals("quantity must be positive", error.getMessage());
    }

    @Test
    @DisplayName("ensure zgłasza IllegalStateException - zawinił dostawca")
    void ensureBlamesSupplier() {
        var error = assertThrows(IllegalStateException.class, () -> Contracts.ensure(false, "available must not be negative"));
        assertEquals("available must not be negative", error.getMessage());
    }

    @Test
    @DisplayName("spełniony warunek nie zgłasza niczego")
    void satisfiedConditionsPass() {
        Contracts.require(true, "x");
        Contracts.ensure(true, "y");
    }
}
