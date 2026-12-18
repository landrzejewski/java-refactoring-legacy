package pl.training.workshop.m6.s03_type_code_class;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s03 step4")
final class Step4Test extends OrderRecordsContractTest {
    @Override
    protected OrderRecords newBackOffice() {
        return new pl.training.workshop.m6.s03_type_code_class.step4.BackOffice();
    }

    @Override
    protected boolean keepsUnknownCodeAsIs() {
        return false;
    }
}
