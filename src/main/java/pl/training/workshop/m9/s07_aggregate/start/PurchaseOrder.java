package pl.training.workshop.m9.s07_aggregate.start;

import java.util.ArrayList;
import java.util.List;

/**
 * Start: model anemiczny. Zamówienie ma tylko pola i metody dostępowe, a jego niezmienniki sprawdzają
 * - każda inaczej - trzy usługi: {@link CheckoutService}, {@link ImportService} i {@link AdminPanel}.
 * {@link #getLines()} zwraca wewnętrzną listę, więc każdy może dodać pozycję z pominięciem reguł.
 */
class PurchaseOrder {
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

    void setStatus(String status) {
        this.status = status;
    }

    List<OrderLine> getLines() {
        return lines;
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
