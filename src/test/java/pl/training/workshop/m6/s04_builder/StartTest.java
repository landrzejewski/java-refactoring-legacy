package pl.training.workshop.m6.s04_builder;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s04 start")
final class StartTest extends ManifestExportContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.workshop.m6.s04_builder.start.CourierManifestExporter();
    }
}
