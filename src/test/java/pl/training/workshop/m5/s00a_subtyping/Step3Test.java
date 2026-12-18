package pl.training.workshop.m5.s00a_subtyping;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s00a_subtyping.step3.ArchivedInvoice;
import pl.training.workshop.m5.s00a_subtyping.step3.Billing;
import pl.training.workshop.m5.s00a_subtyping.step3.Invoice;
import pl.training.workshop.m5.s00a_subtyping.step3.InvoiceSender;

@DisplayName("m5/s00a step3")
final class Step3Test extends SubtypingContractTest {
    @Override
    protected BillingOperations newBilling(Mailbox mailbox) {
        return new Billing(mailbox);
    }

    @Override
    protected InvoiceOperations newInvoice(String number, String customerEmail, List<BigDecimal> lineAmounts) {
        return new Invoice(number, customerEmail, lineAmounts);
    }

    @Override
    protected ArchiveEntry newArchivedInvoice(String number, int fiscalYear, List<BigDecimal> lineAmounts) {
        return new ArchivedInvoice(number, fiscalYear, lineAmounts);
    }

    @Override
    protected void send(InvoiceOperations invoice, Mailbox mailbox) {
        new InvoiceSender(mailbox).send((Invoice) invoice);
    }
}
