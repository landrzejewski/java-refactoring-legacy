package pl.training.workshop.m5.s03_extract_superclass.step4;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Faktura sprzedaży. Seria domyślna to FV, faktury zaliczkowe mają serię FZ. */
public class Invoice extends Document {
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
    public BigDecimal signedNet() {
        return net();
    }

    @Override
    protected String prefix() {
        return series + "/";
    }
}
