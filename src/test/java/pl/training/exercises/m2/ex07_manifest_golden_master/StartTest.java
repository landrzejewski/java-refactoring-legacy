package pl.training.exercises.m2.ex07_manifest_golden_master;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex07 start")
final class StartTest extends ManifestContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.exercises.m2.ex07_manifest_golden_master.start.ShipmentManifestExporter();
    }
}
