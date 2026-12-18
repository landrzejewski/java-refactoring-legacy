package pl.training.workshop.m9.s07_aggregate.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.OrderClosed;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/**
 * Krok 2: korzeń agregatu jedynym wejściem. Stan zmieniają tylko operacje dziedzinowe ({@link #addLine},
 * {@link #markPaid}); {@link #lines()} zwraca kopię, a pozycje odwołują się do produktu przez {@link ProductId}.
 */
class PurchaseOrder {
    static final int MAX_LINES = 20;

    private final String id;
    private final Money approvedLimit;
    private String status = "OPEN";
    private final List<OrderLine> lines = new ArrayList<>();

    PurchaseOrder(String id, Money approvedLimit) {
        this.id = id;
        this.approvedLimit = approvedLimit;
    }

    String getId() {
        return id;
    }

    Money getApprovedLimit() {
        return approvedLimit;
    }

    String getStatus() {
        return status;
    }

    void markPaid() {
        status = "PAID";
    }

    /** Kopia: zmiana listy poza zamówieniem nie omija reguł. */
    List<OrderLine> lines() {
        return List.copyOf(lines);
    }

    /** Jedyne miejsce niezmienników. Kolejność strażników decyduje o zgłaszanym błędzie (slajd 7.7). */
    void addLine(ProductId product, int quantity, Money price) {
        if (!status.equals("OPEN")) {
            throw new OrderClosed(id);
        }
        if (lines.size() >= MAX_LINES) {
            throw new TooManyLines(id);
        }
        if (getTotal().plus(price.times(quantity)).isGreaterThan(approvedLimit)) {
            throw new LimitExceeded(id);
        }
        lines.add(new OrderLine(product, quantity, price)); // zmiana dopiero po sprawdzeniu wszystkich reguł
    }

    Money getTotal() {
        Money total = Money.ZERO;
        for (OrderLine line : lines) {
            total = total.plus(line.value());
        }
        return total;
    }

    /** Symulacja odczytu z bazy: repozytorium przechowuje kopię i każde wczytanie daje nowy obiekt. */
    PurchaseOrder copy() {
        PurchaseOrder copy = new PurchaseOrder(id, approvedLimit);
        copy.status = status;
        copy.lines.addAll(lines);
        return copy;
    }
}
