package pl.training.workshop.m5.s00a_subtyping.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s00a_subtyping.ArchiveEntry;
import pl.training.workshop.m5.s00a_subtyping.BillingOperations;
import pl.training.workshop.m5.s00a_subtyping.InvoiceOperations;
import pl.training.workshop.m5.s00a_subtyping.Mailbox;

/**
 * Krok 1: klient przestaje traktować archiwum jak faktury. Faktury sprzedaży i archiwalne leżą w osobnych
 * listach, więc pętle nie muszą już filtrować {@code instanceof ArchivedInvoice}.
 */
public class Billing implements BillingOperations {
    private final List<Invoice> register = new ArrayList<>();
    private final List<ArchivedInvoice> archive = new ArrayList<>();
    private final InvoiceSender sender;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Billing(Mailbox mailbox) {
        this.sender = new InvoiceSender(mailbox);
    }

    @Override
    public InvoiceOperations issue(String number, String customerEmail, List<BigDecimal> lineAmounts) {
        Invoice invoice = new Invoice(number, customerEmail, lineAmounts);
        register.add(invoice);
        return invoice;
    }

    @Override
    public ArchiveEntry importArchived(String number, int fiscalYear, List<BigDecimal> lineAmounts) {
        ArchivedInvoice archived = new ArchivedInvoice(number, fiscalYear, lineAmounts);
        archive.add(archived);
        return archived;
    }

    @Override
    public int sendPending() {
        int sent = 0;
        for (Invoice invoice : register) {
            if (invoice.isSent()) {
                continue;
            }
            sender.send(invoice);
            sent++;
        }
        return sent;
    }

    @Override
    public BigDecimal archiveTotal(int fiscalYear) {
        BigDecimal total = BigDecimal.ZERO;
        for (ArchivedInvoice archived : archive) {
            if (archived.fiscalYear() == fiscalYear) {
                total = total.add(archived.total());
            }
        }
        return total;
    }
}
