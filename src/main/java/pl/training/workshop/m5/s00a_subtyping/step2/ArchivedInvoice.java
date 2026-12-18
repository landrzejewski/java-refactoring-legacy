package pl.training.workshop.m5.s00a_subtyping.step2;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m5.s00a_subtyping.ArchiveEntry;

/**
 * Start: faktura z lat ubiegłych zaimportowana ze starego systemu. Ktoś napisał {@code extends Invoice},
 * żeby nie pisać drugi raz {@code total()}.
 *
 * <p>{@code extends} dało przy okazji podtypowanie: dla kompilatora archiwalna faktura jest fakturą, więc da się
 * ją przekazać do {@code InvoiceSender.send(Invoice)}, dopisać do rejestru faktur i skorygować. Klasa broni się
 * nadpisaniami, które rzucają wyjątek (wzmocniony warunek wstępny - naruszenie zasady Liskov), a klienci
 * sprawdzają {@code instanceof ArchivedInvoice}.
 */
public class ArchivedInvoice extends Invoice implements ArchiveEntry {
    private final int fiscalYear;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ArchivedInvoice(String number, int fiscalYear, List<BigDecimal> lineAmounts) {
        super(number, null, lineAmounts); // archiwum nie zna adresu klienta
        this.fiscalYear = fiscalYear;
    }

    @Override
    public int fiscalYear() {
        return fiscalYear;
    }

    @Override
    public void markSent() {
        throw new UnsupportedOperationException("archived invoice " + number() + " cannot be sent");
    }

    @Override
    public void correct(BigDecimal amount) {
        throw new UnsupportedOperationException("archived invoice " + number() + " cannot be corrected");
    }
}
