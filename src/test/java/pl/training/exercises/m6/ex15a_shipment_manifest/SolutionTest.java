package pl.training.exercises.m6.ex15a_shipment_manifest;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex15a solution")
final class SolutionTest extends ManifestValidationContractTest {
    @Override
    protected ManifestValidation newValidator(Clock clock) {
        return new pl.training.exercises.m6.ex15a_shipment_manifest.solution.ShipmentManifestValidator(clock);
    }
}
