package pl.training.exercises.m9.ex04_returns_layers.solution.returns.application;

import java.math.BigDecimal;

/** Wynik przypadku użycia dla kanału: numer zgłoszenia i kwota zwrotu. */
public record AcceptedReturn(String id, BigDecimal refund) {
}
