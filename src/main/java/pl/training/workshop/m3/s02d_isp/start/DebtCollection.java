package pl.training.workshop.m3.s02d_isp.start;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.Reminders;

/**
 * Windykacja: potrzebuje tylko listy nieopłaconych faktur, a zależy od całego {@link InvoiceService}.
 * Dubler w teście musi implementować cztery metody. Konstruktor używany przez testy - typ parametru zmienia
 * się w kroku 2 na węższy.
 */
public final class DebtCollection implements Reminders {
    private final InvoiceService invoices;

    public DebtCollection(InvoiceService invoices) {
        this.invoices = invoices;
    }

    @Override
    public List<String> reminders(LocalDate today) {
        List<String> letters = new ArrayList<>();
        for (Invoice invoice : invoices.unpaid(today)) {
            letters.add("Przypomnienie: " + invoice.id().value() + " na " + invoice.amount() + " zł, termin minął "
                    + invoice.due());
        }
        return letters;
    }
}
