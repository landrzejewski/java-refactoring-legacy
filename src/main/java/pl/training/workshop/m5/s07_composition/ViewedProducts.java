package pl.training.workshop.m5.s07_composition;

import java.util.Collection;

/**
 * Kontrakt sceny: operacje śledzenia oglądanych produktów, których używają klienci. Implementuje go klasa
 * {@code ViewedProductsTracker} każdego wariantu (konstruktor bezparametrowy - nie zmieniaj go).
 *
 * <p>Kontrakt celowo NIE wymaga, żeby tracker był zbiorem ({@code Set}): po kroku 3 nim nie jest.
 * Sygnatury są takie jak w {@code Set}, bo klasa przekazująca powtarza sygnatury metod, do których deleguje.
 */
public interface ViewedProducts {
    /** Odnotowuje wyświetlenie produktu. Zwraca true, gdy produkt oglądany jest pierwszy raz. */
    boolean add(String productId);

    /** Odnotowuje wyświetlenie każdego z produktów. Zwraca true, gdy choć jeden był nowy. */
    boolean addAll(Collection<? extends String> productIds);

    boolean contains(Object productId);

    /** Liczba różnych obejrzanych produktów. */
    int size();

    /** Liczba wszystkich wyświetleń, także powtórnych. */
    int viewCount();
}
