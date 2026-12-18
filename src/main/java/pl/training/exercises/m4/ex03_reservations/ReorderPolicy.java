package pl.training.exercises.m4.ex03_reservations;

import java.time.LocalDate;

/** Kontrakt ćwiczenia: czy zamówić towar u dostawcy. Nie zmieniaj. */
public interface ReorderPolicy {
    boolean needsReorder(StockItem item, LocalDate today);
}
