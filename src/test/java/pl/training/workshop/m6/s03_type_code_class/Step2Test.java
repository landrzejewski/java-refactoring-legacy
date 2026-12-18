package pl.training.workshop.m6.s03_type_code_class;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s03 step2")
final class Step2Test extends OrderRecordsContractTest {
    @Override
    protected OrderRecords newBackOffice() {
        return new pl.training.workshop.m6.s03_type_code_class.step2.BackOffice();
    }

    @Override
    protected boolean keepsUnknownCodeAsIs() {
        return false;
    }
}
