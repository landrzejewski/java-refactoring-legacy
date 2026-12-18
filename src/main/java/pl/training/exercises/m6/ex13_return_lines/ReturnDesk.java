package pl.training.exercises.m6.ex13_return_lines;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt ćwiczenia: dwa przyciski kasy zwrotów, przez które testy rozmawiają ze start i solution.
 * Nie zmieniaj go. Refaktoryzujesz {@code ReturnService} i to, jak kasa z niego korzysta.
 */
public interface ReturnDesk {
    /** Zwrot jednej pozycji. Zwraca kwotę przelaną klientowi. */
    BigDecimal returnOne(String orderId, ReturnLine line);

    /** Zwrot kilku pozycji jednego zamówienia w jednej operacji. Zwraca kwotę przelaną klientowi. */
    BigDecimal returnAll(String orderId, List<ReturnLine> lines);
}
