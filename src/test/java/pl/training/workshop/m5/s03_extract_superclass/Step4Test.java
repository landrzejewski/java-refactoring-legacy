package pl.training.workshop.m5.s03_extract_superclass;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s03_extract_superclass.step4.CreditNote;
import pl.training.workshop.m5.s03_extract_superclass.step4.Invoice;
import pl.training.workshop.m5.s03_extract_superclass.step4.VatRegister;

@DisplayName("m5/s03 step4")
final class Step4Test extends DocumentContractTest {
    @Override
    protected TaxDocument newInvoice(String number, LocalDate issueDate, BigDecimal net) {
        return new Invoice(number, issueDate, net);
    }

    @Override
    protected TaxDocument newInvoice(String series, String number, LocalDate issueDate, BigDecimal net) {
        return new Invoice(series, number, issueDate, net);
    }

    @Override
    protected TaxDocument newCreditNote(String number, LocalDate issueDate, BigDecimal net) {
        return new CreditNote(number, issueDate, net);
    }

    @Override
    protected VatRegisterOperations newRegister() {
        return new VatRegister();
    }
}
