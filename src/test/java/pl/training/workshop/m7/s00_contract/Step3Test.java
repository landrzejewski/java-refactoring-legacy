package pl.training.workshop.m7.s00_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s00 step3")
final class Step3Test extends OrderLineImportContractTest {
    @Override
    protected OrderLineImport newImporter() {
        return new pl.training.workshop.m7.s00_contract.step3.OrderLineImporter();
    }

    @Override
    protected boolean returnsImmutableCopy() {
        return true; // krok 3: jawna zmiana kontraktu (List.copyOf), test zmieniony w tym samym commicie
    }
}
