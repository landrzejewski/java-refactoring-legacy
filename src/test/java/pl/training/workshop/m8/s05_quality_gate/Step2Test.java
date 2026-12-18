package pl.training.workshop.m8.s05_quality_gate;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s05 step2")
final class Step2Test extends QualityGateContractTest {
    @Override
    protected DeliveryFees fees() {
        return new pl.training.workshop.m8.s05_quality_gate.step2.DeliveryZones();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s05_quality_gate.step2";
    }

    @Override
    protected boolean hasBaseline() {
        return true;
    }
}
