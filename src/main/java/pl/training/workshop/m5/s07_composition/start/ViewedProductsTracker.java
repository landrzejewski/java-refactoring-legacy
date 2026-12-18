package pl.training.workshop.m5.s07_composition.start;

import java.util.HashSet;

import pl.training.workshop.m5.s07_composition.ViewedProducts;

/**
 * Start: tracker oglądanych produktów dziedziczy po {@code HashSet}, „bo to przecież zbiór”, i nadpisuje tylko
 * {@code add}, żeby liczyć wyświetlenia.
 *
 * <p>{@code addAll} nie jest nadpisane, a mimo to liczy poprawnie - tylko dlatego, że {@code HashSet.addAll}
 * (z {@code AbstractCollection}) woła {@code add} dla każdego elementu. To szczegół implementacji JDK,
 * nieopisany w kontrakcie {@code HashSet}: krucha klasa bazowa (slajd 5.7, „Dziedziczenie a hermetyzacja”).
 */
public class ViewedProductsTracker extends HashSet<String> implements ViewedProducts {
    private int viewCount;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ViewedProductsTracker() {
    }

    @Override
    public boolean add(String productId) {
        viewCount++;
        return super.add(productId);
    }

    @Override
    public int viewCount() {
        return viewCount;
    }
}
