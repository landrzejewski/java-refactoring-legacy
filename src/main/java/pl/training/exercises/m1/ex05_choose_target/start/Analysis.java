package pl.training.exercises.m1.ex05_choose_target.start;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m1.ex05_choose_target.TargetAnalysis;

/**
 * Tu pracujesz. Narzędzia z pakietu {@code pl.training.workshop.m1.s05_metrics.metrics} wolno (i warto) użyć.
 * Dopóki metoda zwraca wartość „nie policzone”, jej testy są pomijane.
 */
public class Analysis implements TargetAnalysis {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Analysis() {
    }

    @Override
    public int lcom() {
        return -1; // TODO: Cohesion.lcom(BackOfficeShape.FIELDS_BY_METHOD)
    }

    @Override
    public List<Set<String>> methodClusters() {
        return List.of(); // TODO: grupy metod połączone wspólnymi polami
    }

    @Override
    public String refactoringTarget(String gitLog, Map<String, Integer> complexity) {
        return null; // TODO: HotspotRanking
    }
}
