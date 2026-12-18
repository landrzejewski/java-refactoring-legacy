package pl.training.workshop.m4.s08_encapsulate_collection.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;
import pl.training.workshop.m4.s08_encapsulate_collection.OrderView;

/**
 * Start: zamówienie oddaje swoją wewnętrzną listę pozycji. Suma jest przechowywana i każdy klient, który
 * zmienił listę, musi pamiętać o {@code recalculateTotal()}. Blokada zmian po wysyłce istnieje tylko w
 * kontrolerze koszyka.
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

    public void recalculateTotal() {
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
