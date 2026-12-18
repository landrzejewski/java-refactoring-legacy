package pl.training.workshop.m8.s05_quality_gate;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s05 step3")
final class Step3Test extends QualityGateContractTest {
    @Override
    protected DeliveryFees fees() {
        return new pl.training.workshop.m8.s05_quality_gate.step3.DeliveryZones();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s05_quality_gate.step3";
    }

    @Override
    protected boolean hasBaseline() {
        return true;
    }
}
