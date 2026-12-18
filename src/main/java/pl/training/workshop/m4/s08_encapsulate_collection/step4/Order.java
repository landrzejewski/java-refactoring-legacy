package pl.training.workshop.m4.s08_encapsulate_collection.step4;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;
import pl.training.workshop.m4.s08_encapsulate_collection.OrderView;

/**
 * Krok 4: {@code setLines} kopiuje otrzymaną listę. Wcześniej zamówienie trzymało listę klienta, więc klient
 * mógł ją potem zmieniać bez wiedzy zamówienia (i bez przeliczenia sumy).
 *
 * <p>Getter zwraca kopię, setter kopiuje: jedyną drogą zmiany pozycji są metody zamówienia.
 */
public class Order implements OrderView {
    private final String id;
    private final List<OrderLine> lines = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;
    private boolean shipped;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }

    @Override
    public BigDecimal total() {
        return total;
    }

    public void addLine(OrderLine line) {
        ensureNotShipped();
        lines.add(line);
        recalculateTotal();
    }

    public void removeLine(String sku) {
        ensureNotShipped();
        lines.removeIf(line -> line.sku().equals(sku));
        recalculateTotal();
    }

    private void ensureNotShipped() {
        if (shipped) {
            throw new IllegalStateException("zamówienie " + id + " zostało już wysłane");
        }
    }

    private void recalculateTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            sum = sum.add(line.amount());
        }
        total = sum;
    }

    @Override
    public void setLines(List<OrderLine> lines) {
        this.lines.clear();
        this.lines.addAll(lines);
        recalculateTotal();
    }

    @Override
    public void ship() {
        shipped = true;
    }

    @Override
    public boolean isShipped() {
        return shipped;
    }
}
