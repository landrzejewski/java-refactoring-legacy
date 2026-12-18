package pl.training.workshop.m8.s05_quality_gate;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s05 start")
final class StartTest extends QualityGateContractTest {
    @Override
    protected DeliveryFees fees() {
        return new pl.training.workshop.m8.s05_quality_gate.start.DeliveryZones();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s05_quality_gate.start";
    }

    @Override
    protected boolean hasBaseline() {
        return false;
    }
}
