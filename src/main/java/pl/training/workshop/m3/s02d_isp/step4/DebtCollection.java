package pl.training.workshop.m3.s02d_isp.step4;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.Reminders;

/**
 * Krok 2: windykacja zależy tylko od roli {@link Receivables}. Zmiana sygnatury {@code monthlyRevenue} jej
 * nie dotyczy, a dubler w teście to jednometodowa lambda.
 */
public final class DebtCollection implements Reminders {
    private final Receivables invoices;

    public DebtCollection(Receivables invoices) {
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
