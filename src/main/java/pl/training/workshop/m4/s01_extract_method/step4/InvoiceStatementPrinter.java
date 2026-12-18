package pl.training.workshop.m4.s01_extract_method.step4;

import java.math.BigDecimal;

import pl.training.workshop.m4.s01_extract_method.AuditLog;
import pl.training.workshop.m4.s01_extract_method.Invoice;
import pl.training.workshop.m4.s01_extract_method.InvoiceLine;
import pl.training.workshop.m4.s01_extract_method.StatementOutput;
import pl.training.workshop.m4.s01_extract_method.StatementPrinter;

/**
 * Krok 4: decyzja o anulowaniu wyodrębniona do {@code isCancelled}, a {@code return} zostaje w {@code print}.
 *
 * <p>Blok z {@code return "CANCELLED"} przekazywał sterowanie poza fragment. Przeniesiony w całości do metody
 * {@code void} kończyłby tylko nową metodę, a {@code print} szedłby dalej: audyt i szczegóły anulowanej faktury.
 * Dlatego nowa metoda zwraca decyzję jako wartość logiczną, a wyjście z {@code print} zostaje w wywołującym.
 *
 * <p>{@code print} czyta się teraz jak opis przebiegu: nagłówek, decyzja, suma, audyt, szczegóły.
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

        if (isCancelled(invoice)) {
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

    /** Faktura anulowana albo storno: drukujemy tylko znacznik, bez kwot i bez wpisu w audycie. */
    private boolean isCancelled(Invoice invoice) {
        return "CANCELLED".equals(invoice.status()) || "VOID".equals(invoice.status());
    }
}
