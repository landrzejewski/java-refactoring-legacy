package pl.training.workshop.m5.s07_composition.step3;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import pl.training.workshop.m5.s07_composition.ViewedProducts;

/**
 * Krok 3: kompozycja zamiast dziedziczenia. Tracker używa zbioru, a nie jest zbiorem. Udostępnia tylko operacje
 * potrzebne klientom, a klasa jest {@code final} - nie zaprojektowano jej do dziedziczenia (Bloch, Item 19).
 *
 * <p>Skutki (slajd „Skutki zastąpienia dziedziczenia kompozycją”): tracker nie jest już {@code Set}, a
 * {@code equals}/{@code hashCode}/{@code toString} pochodzą z {@code Object}. Dwa trackery z tymi samymi
 * produktami nie są już równe.
 */
public final class ViewedProductsTracker implements ViewedProducts {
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
