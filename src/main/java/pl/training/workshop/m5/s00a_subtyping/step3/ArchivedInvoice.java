package pl.training.workshop.m5.s00a_subtyping.step3;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m5.s00a_subtyping.ArchiveEntry;

/**
 * Krok 3: faktura archiwalna nie jest już podtypem {@code Invoice}. Wspólny kod (suma pozycji) dostaje od
 * współpracownika {@link InvoiceLines}, a nie z klasy bazowej.
 *
 * <p>Zniknęły nadpisania rzucające {@code UnsupportedOperationException}: klasa nie ma metod {@code markSent} ani
 * {@code correct}, więc nie musi ich odrzucać. Próba przekazania jej do {@code InvoiceSender.send(Invoice)} jest
 * teraz błędem kompilacji, a nie wyjątkiem w czasie działania.
 */
public final class ArchivedInvoice implements ArchiveEntry {
    private final String number;
    private final int fiscalYear;
    private final InvoiceLines lines;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ArchivedInvoice(String number, int fiscalYear, List<BigDecimal> lineAmounts) {
        this.number = number;
        this.fiscalYear = fiscalYear;
        this.lines = new InvoiceLines(lineAmounts);
    }

    @Override
    public String number() {
        return number;
    }

    @Override
    public int fiscalYear() {
        return fiscalYear;
    }

    @Override
    public BigDecimal total() {
        return lines.total();
    }
}
