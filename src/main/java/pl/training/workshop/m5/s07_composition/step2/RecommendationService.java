package pl.training.workshop.m5.s07_composition.step2;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m5.s07_composition.Recommendations;
import pl.training.workshop.m5.s07_composition.ViewedProducts;

/** Poleca bestsellery, których klient jeszcze nie oglądał. */
public class RecommendationService implements Recommendations {
    private final List<String> bestsellers;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RecommendationService(List<String> bestsellers) {
        this.bestsellers = List.copyOf(bestsellers);
    }

    @Override
    public List<String> recommendFor(ViewedProducts viewed, int limit) {
        ViewedProductsTracker tracker = (ViewedProductsTracker) viewed;
        return exclude(tracker.viewedSnapshot()).stream().limit(limit).toList(); // kopia, nie sam tracker
    }

    private List<String> exclude(Set<String> viewed) {
        Set<String> candidates = new LinkedHashSet<>(bestsellers);
        candidates.removeAll(viewed);
        return List.copyOf(candidates);
    }
}
