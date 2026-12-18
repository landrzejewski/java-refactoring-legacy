package pl.training.workshop.m5.s03_extract_superclass.step1;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import pl.training.workshop.m5.s03_extract_superclass.TaxDocument;

/** Faktura sprzedaży. Seria domyślna to FV, faktury zaliczkowe mają serię FZ. */
public class Invoice extends Document implements TaxDocument {
    private final String series;
    private final String number;
    private final LocalDate issueDate;
    private final BigDecimal net;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String number, LocalDate issueDate, BigDecimal net) {
        this("FV", number, issueDate, net);
    }

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String series, String number, LocalDate issueDate, BigDecimal net) {
        this.series = series;
        this.number = number;
        this.issueDate = issueDate;
        this.net = net;
    }

    @Override
    public String number() {
        return number;
    }

    public LocalDate issueDate() {
        return issueDate;
    }

    @Override
    public BigDecimal net() {
        return net;
    }

    @Override
    public boolean isIssuedIn(YearMonth month) {
        return issueDate.getYear() == month.getYear() && issueDate.getMonth() == month.getMonth();
    }

    @Override
    public String formattedNumber() {
        return series + "/" + number;
    }
}
