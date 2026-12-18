package pl.training.exercises.m1.ex07_label_printer.solution;

import java.util.List;

import pl.training.exercises.m1.ex07_label_printer.Strategy;
import pl.training.exercises.m1.ex07_label_printer.StrategyDecision;

/** Rozwiązanie wzorcowe: decyzja-hipoteza dla drukarki etykiet. Uzasadnienie: README ćwiczenia. */
public final class LabelDecision {

    private LabelDecision() {
    }

    public static StrategyDecision decide() {
        return new StrategyDecision(
                Strategy.LOCAL_REFACTOR,
                List.of(Strategy.LEAVE, Strategy.LOCAL_REFACTOR, Strategy.REWRITE),
                "1 dzień: przenieść 4 reguły z LabelRewriteGapTest do nowej drukarki i wydrukować obiema "
                        + "etykiety z ostatniego tygodnia; porównać teksty",
                List.of("porównanie pokaże regułę spoza listy luk -> zostajemy przy refaktoryzacji lokalnej",
                        "przewoźnik zmieni format etykiety przed końcem eksperymentu -> ponowna ocena",
                        "przekroczony limit 1 dnia -> przerywamy przepisanie"));
    }
}
