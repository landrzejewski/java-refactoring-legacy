package pl.training.workshop.m1.s05_metrics.metrics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * LCOM Chidambera i Kemerera (slajd 1.5): P - Q, gdzie P to liczba par metod bez wspólnego pola, a Q - liczba
 * par ze wspólnym polem; wynik ujemny zastępuje się zerem. Wysoka wartość: grupy metod na rozłącznych danych.
 */
public final class Cohesion {

    private Cohesion() {
    }

    /** @param fieldsByMethod pola klasy używane przez każdą metodę */
    public static int lcom(Map<String, Set<String>> fieldsByMethod) {
        List<Set<String>> methods = new ArrayList<>(fieldsByMethod.values());
        int disjoint = 0;
        int sharing = 0;
        for (int i = 0; i < methods.size(); i++) {
            for (int j = i + 1; j < methods.size(); j++) {
                if (Collections.disjoint(methods.get(i), methods.get(j))) {
                    disjoint++;
                } else {
                    sharing++;
                }
            }
        }
        return Math.max(0, disjoint - sharing);
    }
}
