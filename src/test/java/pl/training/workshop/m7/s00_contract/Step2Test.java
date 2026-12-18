package pl.training.workshop.m7.s00_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s00 step2")
final class Step2Test extends OrderLineImportContractTest {
    @Override
    protected OrderLineImport newImporter() {
        return new pl.training.workshop.m7.s00_contract.step2.OrderLineImporter();
    }
}
