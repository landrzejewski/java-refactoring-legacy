package pl.training.exercises.m5.ex00a_archived_order.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m5.ex00a_archived_order.HistoricalOrder;

/** Zamówienie z lat ubiegłych do raportów sprzedaży. Dziedziczy po {@code Order}, „żeby mieć total()”. */
public class ArchivedOrder extends Order implements HistoricalOrder {
    private final int year;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ArchivedOrder(String number, int year, List<BigDecimal> lineAmounts) {
        super(number, null, lineAmounts);
        this.year = year;
    }

    @Override
    public int year() {
        return year;
    }

    @Override
    public void addLine(BigDecimal amount) {
        throw new UnsupportedOperationException("archived order " + number() + " is read-only");
    }

    @Override
    public void markShipped() {
        throw new UnsupportedOperationException("archived order " + number() + " cannot be shipped");
    }
}
