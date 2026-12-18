package pl.training.workshop.m6.s03_type_code_class;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s03 step3")
final class Step3Test extends OrderRecordsContractTest {
    @Override
    protected OrderRecords newBackOffice() {
        return new pl.training.workshop.m6.s03_type_code_class.step3.BackOffice();
    }

    @Override
    protected boolean keepsUnknownCodeAsIs() {
        return false;
    }
}
