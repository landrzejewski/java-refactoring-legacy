package pl.training.workshop.m6.s13_one_many;

/**
 * Specyfikacja produktu - Komponent w nomenklaturze Kompozytu (slajd 6.13).
 * Kontrakt sceny: nie zmieniaj. Kompozyt {@code AllOf} pojawia się w pakietach kroków i implementuje ten interfejs.
 */
@FunctionalInterface
public interface Spec {
    boolean isSatisfiedBy(Product product);
}
