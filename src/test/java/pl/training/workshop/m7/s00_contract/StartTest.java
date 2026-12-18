package pl.training.workshop.m7.s00_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s00 start")
final class StartTest extends OrderLineImportContractTest {
    @Override
    protected OrderLineImport newImporter() {
        return new pl.training.workshop.m7.s00_contract.start.OrderLineImporter();
    }
}
