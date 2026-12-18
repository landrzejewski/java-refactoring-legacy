package pl.training.workshop.m5.s03_extract_superclass.step2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import pl.training.workshop.m5.s03_extract_superclass.TaxDocument;

/** Faktura sprzedaży. Seria domyślna to FV, faktury zaliczkowe mają serię FZ. */
public class Invoice extends Document implements TaxDocument {
    private final String series;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String number, LocalDate issueDate, BigDecimal net) {
        this("FV", number, issueDate, net);
    }

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String series, String number, LocalDate issueDate, BigDecimal net) {
        super(number, issueDate, net);
        this.series = series;
    }

    @Override
    public boolean isIssuedIn(YearMonth month) {
        return issueDate().getYear() == month.getYear() && issueDate().getMonth() == month.getMonth();
    }

    @Override
    public String formattedNumber() {
        return series + "/" + number();
    }
}
