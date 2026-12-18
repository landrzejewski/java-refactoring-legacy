package pl.training.workshop.m9.s04_layers;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s04 step2")
final class Step2Test extends LayersContractTest {
    @Override
    protected OrderApi newApp() {
        return new pl.training.workshop.m9.s04_layers.step2.OrderApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s04_layers.step2";
    }

    /** Po podziale na podpakiety widać, że dziedzina i aplikacja zależą jeszcze od DAO z infrastruktury. */
    @Override
    protected Set<String> knownViolations() {
        return Set.of("application -> infrastructure", "domain -> infrastructure");
    }
}
