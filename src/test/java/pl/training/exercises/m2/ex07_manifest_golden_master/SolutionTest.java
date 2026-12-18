package pl.training.exercises.m2.ex07_manifest_golden_master;

import java.time.Clock;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex07 solution")
final class SolutionTest extends ManifestContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.exercises.m2.ex07_manifest_golden_master.solution.ShipmentManifestExporter();
    }

    @Override
    protected boolean hasSeams() {
        return true;
    }

    @Override
    protected ManifestExport newExporter(Clock clock, Locale locale) {
        return new pl.training.exercises.m2.ex07_manifest_golden_master.solution.ShipmentManifestExporter(clock, locale);
    }
}
