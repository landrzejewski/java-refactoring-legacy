package pl.training.workshop.m5.s00a_subtyping;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s00a_subtyping.step2.ArchivedInvoice;
import pl.training.workshop.m5.s00a_subtyping.step2.Billing;
import pl.training.workshop.m5.s00a_subtyping.step2.Invoice;
import pl.training.workshop.m5.s00a_subtyping.step2.InvoiceSender;

@DisplayName("m5/s00a step2")
final class Step2Test extends SubtypingContractTest {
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

    @Override
    protected String knownContractViolation() {
        return "ArchivedInvoice extends Invoice odrzuca correct i markSent (UnsupportedOperationException) - naprawia krok 3";
    }
}
