package pl.training.exercises.m3.ex04_returns_use_case.solution.core;

import java.math.BigDecimal;

/** Port wyjściowy przypadku użycia: zapis zgłoszenia zwrotu. */
public interface ReturnRepository {
    long save(String orderId, BigDecimal refund);
}
