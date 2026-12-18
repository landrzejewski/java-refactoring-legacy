package pl.training.workshop.m4.s01_extract_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s01 step3")
final class Step3Test extends StatementPrinterContractTest {
    @Override
    protected StatementPrinter newPrinter(StatementOutput out) {
        return new pl.training.workshop.m4.s01_extract_method.step3.InvoiceStatementPrinter(out);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m4.s01_extract_method.step3";
    }
}
