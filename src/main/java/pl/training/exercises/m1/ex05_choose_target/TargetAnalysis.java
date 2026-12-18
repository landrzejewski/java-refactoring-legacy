package pl.training.exercises.m1.ex05_choose_target;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Kontrakt ćwiczenia: analiza, która ma wskazać cel refaktoryzacji. Nie zmieniaj go. */
public interface TargetAnalysis {
    /** LCOM klasy opisanej w {@link BackOfficeShape}; -1, dopóki nie policzone. */
    int lcom();

    /** Grupy metod połączonych (także pośrednio) wspólnymi polami - kandydaci na osobne klasy. */
    List<Set<String>> methodClusters();

    /** Plik, od którego warto zacząć: pierwszy punkt zapalny; {@code null}, dopóki nie wybrany. */
    String refactoringTarget(String gitLog, Map<String, Integer> complexity);
}
