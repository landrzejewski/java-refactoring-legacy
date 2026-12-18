package pl.training.exercises.m5.ex00a_archived_order.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex00a_archived_order.OrderOperations;

/** Zamówienie: pozycje, adres dostawy i znacznik wysyłki. */
public class Order implements OrderOperations {
    private final String number;
    private final String address;
    private final List<BigDecimal> lineAmounts = new ArrayList<>();
    private boolean shipped;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String number, String address, List<BigDecimal> lineAmounts) {
        this.number = number;
        this.address = address;
        this.lineAmounts.addAll(lineAmounts);
    }

    @Override
    public String number() {
        return number;
    }

    public String address() {
        return address;
    }

    @Override
    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal amount : lineAmounts) {
            total = total.add(amount);
        }
        return total;
    }

    @Override
    public void addLine(BigDecimal amount) {
        if (shipped) {
            throw new IllegalStateException("order " + number + " already shipped");
        }
        lineAmounts.add(amount);
    }

    @Override
    public boolean isShipped() {
        return shipped;
    }

    public void markShipped() {
        if (shipped) {
            throw new IllegalStateException("order " + number + " already shipped");
        }
        shipped = true;
    }
}
