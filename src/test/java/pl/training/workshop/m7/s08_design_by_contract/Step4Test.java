package pl.training.workshop.m7.s08_design_by_contract;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s08 step4")
final class Step4Test extends StockContractTest {
    @Override
    protected Stock newItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step4.StockItem(sku, available);
    }

    @Override
    protected PreorderStock newPreorderItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step4.PreorderStockItem(sku, available);
    }

    @Override
    protected boolean checksPreconditions() {
        return true;
    }

    @Override
    protected boolean reportsInsufficientStock() {
        return true;
    }

    /**
     * Dlaczego kontrole to {@code require/ensure}, a nie {@code assert}: Maven Surefire domyślnie uruchamia testy
     * z opcją {@code -ea}, więc kontrola zapisana jako {@code assert} byłaby w testach aktywna (rzuca
     * {@code AssertionError}), a test sprawdzający tylko, że wywołanie odrzucono, świeciłby na zielono. W produkcji
     * JVM startuje bez {@code -ea} i ta sama kontrola po prostu się nie wykonuje.
     */
    @Test
    @DisplayName("surefire włącza asercje (-ea): assert działa w teście, choć w produkcji zwykle nie")
    void surefireRunsWithAssertionsEnabled() {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true; // przypisanie wykona się tylko przy włączonych asercjach
        assertTrue(assertionsEnabled, "ten test zakłada domyślną konfigurację surefire (enableAssertions=true)");
    }
}
