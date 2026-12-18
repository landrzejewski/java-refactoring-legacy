package pl.training.workshop.m5.s07_composition;

import java.util.List;

/**
 * Kontrakt sceny: rekomendacje bestsellerów z pominięciem obejrzanych produktów. Implementuje go klasa
 * {@code RecommendationService} (konstruktor {@code RecommendationService(List<String> bestsellers)} - nie zmieniaj).
 */
public interface Recommendations {
    List<String> recommendFor(ViewedProducts viewed, int limit);
}
