package pl.training.workshop.m9.s07_aggregate.step4;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.OrderClosed;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/**
 * Krok 4: agregat z wersją. Repozytorium zapisuje go tylko wtedy, gdy w bazie jest wciąż ta wersja, którą
 * wczytaliśmy (blokada optymistyczna). Niezmienniki, dostęp tylko przez korzeń i odwołania przez
 * identyfikator zostają z kroków 1-3.
 */
class PurchaseOrder {
    static final int MAX_LINES = 20;

    private final String id;
    private final Money approvedLimit;
    private String status = "OPEN";
    private final List<OrderLine> lines = new ArrayList<>();
    private int version;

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

    int version() {
        return version;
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
        copy.version = version;
        return copy;
    }

    /** Kopia do zapisu w bazie: {@code SET version = version + 1}. */
    PurchaseOrder nextVersion() {
        PurchaseOrder copy = copy();
        copy.version = version + 1;
        return copy;
    }
}
