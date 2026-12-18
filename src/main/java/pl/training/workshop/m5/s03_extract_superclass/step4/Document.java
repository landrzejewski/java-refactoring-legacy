package pl.training.workshop.m5.s03_extract_superclass.step4;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import pl.training.workshop.m5.s03_extract_superclass.TaxDocument;

/**
 * Krok 3: wspólne metody w klasie bazowej (Pull Up Method, punkt 5.1).
 *
 * <ul>
 *   <li>{@code isIssuedIn} - dwie kopie robiły to samo różnymi sposobami (porównanie roku i miesiąca, przedział
 *       domknięty dat). Zostaje jedna postać, {@code final}, bo żadna podklasa nie ma powodu jej zmieniać.</li>
 *   <li>{@code formattedNumber} - wspólna rola, różny prefiks. Szablon jest {@code final}, a różniący się krok to
 *       abstrakcyjne {@code prefix()} w podklasach (metoda szablonowa, punkt 6.12).</li>
 * </ul>
 *
 * <p>Krok 4: {@code signedNet()} - kwota ze znakiem, z jaką dokument wchodzi do rejestru VAT. Zastępuje parę
 * przeciążeń {@code VatRegister.add(Invoice)} / {@code add(CreditNote)}: wybór przeciążenia robi kompilator według
 * typu zmiennej, a nadpisanie - maszyna wirtualna według klasy obiektu.
 *
 * <p>{@code prefix()} jest wołane przy każdym wywołaniu {@code formattedNumber()}, nigdy w konstruktorze: tutaj
 * pola podklasy (np. seria faktury) nie mają jeszcze wartości.
 */
public abstract class Document implements TaxDocument {
    private final String number;
    private final LocalDate issueDate;
    private final BigDecimal net;

    protected Document(String number, LocalDate issueDate, BigDecimal net) {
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
    public final boolean isIssuedIn(YearMonth month) {
        return YearMonth.from(issueDate).equals(month);
    }

    @Override
    public final String formattedNumber() {
        return prefix() + number;
    }

    /** Netto ze znakiem: faktura na plus, korekta na minus. */
    public abstract BigDecimal signedNet();

    /** Prefiks serii z ukośnikiem, np. {@code "FV/"}. */
    protected abstract String prefix();
}
