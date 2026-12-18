package pl.training.workshop.m4.s01_extract_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s01 step2")
final class Step2Test extends StatementPrinterContractTest {
    @Override
    protected StatementPrinter newPrinter(StatementOutput out) {
        return new pl.training.workshop.m4.s01_extract_method.step2.InvoiceStatementPrinter(out);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m4.s01_extract_method.step2";
    }
}
