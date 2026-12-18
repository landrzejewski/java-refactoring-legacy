package pl.training.workshop.m5.s03_extract_superclass.step3;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s03_extract_superclass.DocumentRow;
import pl.training.workshop.m5.s03_extract_superclass.VatRegisterOperations;

/** Start: dwa przeciążenia {@code add}, dwie listy i dwie pętle - po jednej na każdy rodzaj dokumentu. */
public class VatRegister implements VatRegisterOperations {
    private final List<Invoice> invoices = new ArrayList<>();
    private final List<CreditNote> creditNotes = new ArrayList<>();

    public void add(Invoice invoice) {
        invoices.add(invoice);
    }

    public void add(CreditNote creditNote) {
        creditNotes.add(creditNote);
    }

    @Override
    public void record(DocumentRow row) {
        if (row.correction()) {
            add(new CreditNote(row.number(), row.issueDate(), row.net()));
        } else {
            add(new Invoice(row.number(), row.issueDate(), row.net()));
        }
    }

    @Override
    public BigDecimal monthlyNet(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;
        for (Invoice invoice : invoices) {
            if (invoice.isIssuedIn(month)) {
                total = total.add(invoice.net());
            }
        }
        for (CreditNote creditNote : creditNotes) {
            if (creditNote.isIssuedIn(month)) {
                total = total.subtract(creditNote.net());
            }
        }
        return total;
    }
}
