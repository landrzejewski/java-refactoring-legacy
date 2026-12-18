package pl.training.workshop.m4.s08_encapsulate_collection.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;
import pl.training.workshop.m4.s08_encapsulate_collection.OrderView;

/**
 * Krok 2: obaj klienci zmieniają pozycje wyłącznie przez {@code addLine}/{@code removeLine}. Nikt spoza klasy
 * nie woła już {@code recalculateTotal()}, więc metoda jest prywatna. Getter nadal zwraca wewnętrzną listę -
 * zmieni się dopiero w kroku 3, gdy żaden klient nie pisze przez niego.
 */
public class Order implements OrderView {
    private final String id;
    private List<OrderLine> lines = new ArrayList<>();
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
        return lines;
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
        this.lines = lines;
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
