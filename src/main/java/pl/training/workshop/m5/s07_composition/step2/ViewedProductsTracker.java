package pl.training.workshop.m5.s07_composition.step2;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import pl.training.workshop.m5.s07_composition.ViewedProducts;

/**
 * Krok 2: pole zamiast stanu odziedziczonego i metody delegujące. {@code addAll} jest jawną pętlą po
 * {@code add}, więc liczenie nie zależy już od tego, czy klasa bazowa woła własne metody.
 *
 * <p>Stan pośredni: {@code extends HashSet} jeszcze zostało. Metody, których nie oddelegowano ({@code iterator},
 * {@code remove}, {@code equals}...), działają na odziedziczonym, PUSTYM zbiorze. Dlatego klient dostał kopię
 * w kroku 1, zanim powstało pole, a {@code extends} znika zaraz w kroku 3.
 */
public class ViewedProductsTracker extends HashSet<String> implements ViewedProducts {
    private final Set<String> viewed = new HashSet<>();
    private int viewCount;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ViewedProductsTracker() {
    }

    @Override
    public boolean add(String productId) {
        viewCount++;
        return viewed.add(productId);
    }

    @Override
    public boolean addAll(Collection<? extends String> productIds) {
        boolean changed = false;
        for (String productId : productIds) {
            changed |= add(productId);
        }
        return changed;
    }

    @Override
    public boolean contains(Object productId) {
        return viewed.contains(productId);
    }

    @Override
    public int size() {
        return viewed.size();
    }

    @Override
    public int viewCount() {
        return viewCount;
    }

    /** Krok 1: niemodyfikowalna kopia dla klientów, którzy potrzebują zbioru. Klient nie dostaje już trackera. */
    public Set<String> viewedSnapshot() {
        return Set.copyOf(viewed);
    }
}
