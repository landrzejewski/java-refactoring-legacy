package pl.training.workshop.m5.s03_extract_superclass.step2;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Krok 2: wspólne pola w klasie bazowej (Pull Up Field, punkt 5.1). Pola są {@code private final} i ustawiane
 * przez {@code super(...)} - nie {@code protected}, bo wtedy każda przyszła podklasa i cały pakiet mogłyby je
 * zmieniać poza kontrolą klasy bazowej.
 *
 * <p>Konstruktor jest {@code protected} i tylko przypisuje pola. Nie woła żadnej metody nadpisywalnej.
 */
public abstract class Document {
    private final String number;
    private final LocalDate issueDate;
    private final BigDecimal net;

    protected Document(String number, LocalDate issueDate, BigDecimal net) {
        this.number = number;
        this.issueDate = issueDate;
        this.net = net;
    }

    public String number() {
        return number;
    }

    public LocalDate issueDate() {
        return issueDate;
    }

    public BigDecimal net() {
        return net;
    }
}
