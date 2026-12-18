package pl.training.workshop.m5.s03_extract_superclass.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import pl.training.workshop.m5.s03_extract_superclass.TaxDocument;

/**
 * Nota korygująca: zmniejsza sprzedaż miesiąca o swoją kwotę netto.
 *
 * <p>Start: te same pola i to samo zachowanie co {@code Invoice}, ale bez wspólnego typu. Dwie klasy są wariantami
 * jednego pojęcia - dokumentu sprzedaży - które nie ma jeszcze nazwy w kodzie.
 */
public class CreditNote implements TaxDocument {
    private final String number;
    private final LocalDate issueDate;
    private final BigDecimal net;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CreditNote(String number, LocalDate issueDate, BigDecimal net) {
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
        return !issueDate.isBefore(month.atDay(1)) && !issueDate.isAfter(month.atEndOfMonth());
    }

    @Override
    public String formattedNumber() {
        return String.format("KOR/%s", number);
    }
}
