package pl.training.exercises.m1.ex05_choose_target.solution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m1.ex05_choose_target.BackOfficeShape;
import pl.training.exercises.m1.ex05_choose_target.TargetAnalysis;
import pl.training.workshop.m1.s05_metrics.metrics.Cohesion;
import pl.training.workshop.m1.s05_metrics.metrics.HotspotRanking;

/** Rozwiązanie wzorcowe: LCOM, grupy metod i pierwszy punkt zapalny. */
public class Analysis implements TargetAnalysis {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Analysis() {
    }

    @Override
    public int lcom() {
        return Cohesion.lcom(BackOfficeShape.FIELDS_BY_METHOD);
    }

    /**
     * Składowe spójne grafu „metoda - metoda ze wspólnym polem”. LCOM mówi, ŻE klasa łączy kilka
     * odpowiedzialności; grupy mówią, KTÓRE - to kandydaci do Extract Class (punkt 4.6).
     */
    @Override
    public List<Set<String>> methodClusters() {
        List<Set<String>> clusters = new ArrayList<>();
        List<Set<String>> clusterFields = new ArrayList<>();
        for (var method : BackOfficeShape.FIELDS_BY_METHOD.entrySet()) {
            Set<String> methods = new LinkedHashSet<>(List.of(method.getKey()));
            Set<String> fields = new LinkedHashSet<>(method.getValue());
            for (int i = clusters.size() - 1; i >= 0; i--) {
                if (!Collections.disjoint(clusterFields.get(i), fields)) {
                    methods.addAll(clusters.remove(i));
                    fields.addAll(clusterFields.remove(i));
                }
            }
            clusters.add(methods);
            clusterFields.add(fields);
        }
        return clusters;
    }

    @Override
    public String refactoringTarget(String gitLog, Map<String, Integer> complexity) {
        return HotspotRanking.from(gitLog, complexity).getFirst().file();
    }
}
