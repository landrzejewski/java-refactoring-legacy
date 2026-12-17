package pl.training.exercises.m9.ex01_store_modules.solution.ordering;

import java.math.BigDecimal;
import java.util.List;

/** Zamówienie opublikowane dla innych modułów (np. fakturowania), tylko do odczytu. */
public record OrderDetails(String id, String customer, List<Line> lines, BigDecimal shipping, boolean cancelled) {

    public OrderDetails {
        lines = List.copyOf(lines);
    }

    public record Line(String name, int quantity, BigDecimal unitPrice) {
    }
}
