package pl.training.workshop.m8.s01a_branch_by_abstraction;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m8/s01a step4")
final class Step4Test extends ShippingEngineContractTest {
    @Override
    protected Checkout checkout(Properties config) {
        return new pl.training.workshop.m8.s01a_branch_by_abstraction.step4.CheckoutService(config);
    }

    @Override
    protected Engine engineFor(String setting) {
        return Engine.RULES;
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01a_branch_by_abstraction.step4";
    }

    @Override
    protected boolean hasAbstraction() {
        return true;
    }

    @Test
    @DisplayName("po zamknięciu okna wycofania nie zostaje nic przejściowego: stara implementacja, enum i odczyt przełącznika")
    void transitionalElementsRemoved() {
        assertFalse(variantHasFile("LegacyShippingFee.java"), "stara implementacja");
        assertFalse(variantHasFile("ShippingEngine.java"), "wartości przełącznika");
        assertFalse(variantSources().stream().anyMatch(source -> source.contains("getProperty(\"shipping.engine\"")),
                "odczyt przełącznika");
    }
}
