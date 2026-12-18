package pl.training.workshop.m6.s20_decisionmap.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 (ścieżka A): rola <b>strategii</b> - korekta ceny za dzień jako wymienny algorytm.
 *
 * <p>Interfejs funkcyjny, więc nową politykę można zapisać lambdą (np. "środa seniora" -5.00 w
 * {@code S20SolutionTest}).
 */
@FunctionalInterface
public interface DayPolicy {
    Money apply(Money base);
}
