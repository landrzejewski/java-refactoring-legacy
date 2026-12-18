package pl.training.workshop.m9.s04_layers;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s04 step1")
final class Step1Test extends LayersContractTest {
    @Override
    protected OrderApi newApp() {
        return new pl.training.workshop.m9.s04_layers.step1.OrderApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s04_layers.step1";
    }
}
