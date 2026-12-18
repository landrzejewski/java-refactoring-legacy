package pl.training.workshop.m7.s00_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s00 step1")
final class Step1Test extends OrderLineImportContractTest {
    @Override
    protected OrderLineImport newImporter() {
        return new pl.training.workshop.m7.s00_contract.step1.OrderLineImporter();
    }
}
