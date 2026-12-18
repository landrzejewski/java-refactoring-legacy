package pl.training.workshop.m4.s01_extract_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s01 start")
final class StartTest extends StatementPrinterContractTest {
    @Override
    protected StatementPrinter newPrinter(StatementOutput out) {
        return new pl.training.workshop.m4.s01_extract_method.start.InvoiceStatementPrinter(out);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m4.s01_extract_method.start";
    }
}
