package pl.training.workshop.m4.s01_extract_method.step2;

import java.math.BigDecimal;

import pl.training.workshop.m4.s01_extract_method.AuditLog;
import pl.training.workshop.m4.s01_extract_method.Invoice;
import pl.training.workshop.m4.s01_extract_method.InvoiceLine;
import pl.training.workshop.m4.s01_extract_method.StatementOutput;
import pl.training.workshop.m4.s01_extract_method.StatementPrinter;

/**
 * Krok 2: suma zaległości wyodrębniona do {@code outstandingAmount} (⌥⌘M).
 *
 * <p>Zmienna {@code outstanding} jest modyfikowana we fragmencie i używana po nim, więc staje się wartością
 * zwracaną. Pętla przechodzi do nowej metody w całości, razem z {@code continue}: instrukcja dotyczy pętli
 * we wnętrzu fragmentu, więc nadal się kompiluje i znaczy to samo.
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

        // szczegóły: klient, nieopłacone pozycje, kwota do zapłaty
        out.line("klient: " + invoice.customer());
        for (InvoiceLine line : invoice.lines()) {
            if (line.paid()) {
                continue;
            }
            out.line("  " + line.description() + ": " + line.amount());
        }
        out.line("do zapłaty: " + outstanding);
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
}
