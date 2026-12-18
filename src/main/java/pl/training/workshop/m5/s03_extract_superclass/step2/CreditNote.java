package pl.training.workshop.m5.s03_extract_superclass.step2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import pl.training.workshop.m5.s03_extract_superclass.TaxDocument;

/** Nota korygująca: zmniejsza sprzedaż miesiąca o swoją kwotę netto. */
public class CreditNote extends Document implements TaxDocument {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CreditNote(String number, LocalDate issueDate, BigDecimal net) {
        super(number, issueDate, net);
    }

    @Override
    public boolean isIssuedIn(YearMonth month) {
        return !issueDate().isBefore(month.atDay(1)) && !issueDate().isAfter(month.atEndOfMonth());
    }

    @Override
    public String formattedNumber() {
        return String.format("KOR/%s", number());
    }
}
