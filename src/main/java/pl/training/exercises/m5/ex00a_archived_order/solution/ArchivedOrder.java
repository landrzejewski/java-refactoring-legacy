package pl.training.exercises.m5.ex00a_archived_order.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m5.ex00a_archived_order.HistoricalOrder;

/**
 * Rozwiązanie: zamówienie archiwalne nie jest podtypem {@code Order}. Nie ma metod {@code addLine} ani
 * {@code markShipped}, więc nie musi ich odrzucać, a {@code ShippingService.ship(Order)} go nie przyjmie.
 */
public final class ArchivedOrder implements HistoricalOrder {
    private final String number;
    private final int year;
    private final List<BigDecimal> lineAmounts;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ArchivedOrder(String number, int year, List<BigDecimal> lineAmounts) {
        this.number = number;
        this.year = year;
        this.lineAmounts = List.copyOf(lineAmounts);
    }

    @Override
    public String number() {
        return number;
    }

    @Override
    public int year() {
        return year;
    }

    @Override
    public BigDecimal total() {
        return OrderLines.total(lineAmounts);
    }
}
