package pl.training.workshop.m4.s01_extract_method.start;

import java.math.BigDecimal;

import pl.training.workshop.m4.s01_extract_method.AuditLog;
import pl.training.workshop.m4.s01_extract_method.Invoice;
import pl.training.workshop.m4.s01_extract_method.InvoiceLine;
import pl.training.workshop.m4.s01_extract_method.StatementOutput;
import pl.training.workshop.m4.s01_extract_method.StatementPrinter;

/**
 * Start: zestawienie zaległości dla klienta, odpowiednik {@code printOwing} ze slajdu 4.1.
 *
 * <p>Jedna metoda miesza przebieg operacji (nagłówek, decyzja o anulowaniu, suma, audyt, szczegóły)
 * ze szczegółami każdego kroku. Komentarze przed blokami to sygnały do wyodrębnienia metody.
 */
public class InvoiceStatementPrinter implements StatementPrinter {
    private final StatementOutput out;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceStatementPrinter(StatementOutput out) {
        this.out = out;
    }

    @Override
    public String print(Invoice invoice, AuditLog audit) {
        // nagłówek
        out.line("**********************************");
        out.line("***** Faktura " + invoice.number() + " *****");
        out.line("**********************************");

        // faktura anulowana albo storno: tylko znacznik, bez kwot i bez wpisu w audycie
        if ("CANCELLED".equals(invoice.status()) || "VOID".equals(invoice.status())) {
            out.line("*** ANULOWANA ***");
            return "CANCELLED";
        }

        // suma zaległości: opłacone pozycje pomijamy
        BigDecimal outstanding = BigDecimal.ZERO;
        for (InvoiceLine line : invoice.lines()) {
            if (line.paid()) {
                continue;
            }
            outstanding = outstanding.add(line.amount());
        }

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
}
