package pl.training.workshop.m4.s01_extract_method.step3;

import java.math.BigDecimal;

import pl.training.workshop.m4.s01_extract_method.AuditLog;
import pl.training.workshop.m4.s01_extract_method.Invoice;
import pl.training.workshop.m4.s01_extract_method.InvoiceLine;
import pl.training.workshop.m4.s01_extract_method.StatementOutput;
import pl.training.workshop.m4.s01_extract_method.StatementPrinter;

/**
 * Krok 3: szczegóły wyodrębnione do {@code printDetails} (⌥⌘M).
 *
 * <p>Fragment tylko czyta {@code invoice} i {@code outstanding}, więc oba stają się parametrami. Wpis audytu
 * zostaje w {@code print} dokładnie między sumą a szczegółami: kolejność skutków ubocznych się nie zmienia.
 */
public class InvoiceStatementPrinter implements StatementPrinter {
    private final StatementOutput out;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceStatementPrinter(StatementOutput out) {
        this.out = out;
    }

    @Override
    public String print(Invoice invoice, AuditLog audit) {
        printBanner(invoice);

        // faktura anulowana albo storno: tylko znacznik, bez kwot i bez wpisu w audycie
        if ("CANCELLED".equals(invoice.status()) || "VOID".equals(invoice.status())) {
            out.line("*** ANULOWANA ***");
            return "CANCELLED";
        }

        BigDecimal outstanding = outstandingAmount(invoice);

        audit.record("statement " + invoice.number() + " outstanding " + outstanding);

        printDetails(invoice, outstanding);
        return "PRINTED";
    }

    private void printBanner(Invoice invoice) {
        out.line("**********************************");
        out.line("***** Faktura " + invoice.number() + " *****");
        out.line("**********************************");
    }

    private BigDecimal outstandingAmount(Invoice invoice) {
        BigDecimal outstanding = BigDecimal.ZERO;
        for (InvoiceLine line : invoice.lines()) {
            if (line.paid()) {
                continue;
            }
            outstanding = outstanding.add(line.amount());
        }
        return outstanding;
    }

    private void printDetails(Invoice invoice, BigDecimal outstanding) {
        out.line("klient: " + invoice.customer());
        for (InvoiceLine line : invoice.lines()) {
            if (line.paid()) {
                continue;
            }
            out.line("  " + line.description() + ": " + line.amount());
        }
        out.line("do zapłaty: " + outstanding);
    }
}
