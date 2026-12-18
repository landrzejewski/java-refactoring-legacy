package pl.training.workshop.m6.s13_one_many.step2;

import java.util.List;

import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Kompozyt specyfikacji: „wszystkie z” (slajd 6.13). Ma ten sam interfejs co pojedyncza specyfikacja,
 * więc metoda dla jednego elementu obsłuży też grupę, a grupa może zawierać inne grupy.
 *
 * <p>Wynik dla pustej grupy należy do definicji kompozytu: {@code allMatch} na pustej liście daje
 * {@code true}, czyli pusta grupa przepuszcza każdy produkt - tak samo jak stara metoda listowa.
 * Kompozyt „którekolwiek z” na {@code anyMatch} dałby {@code false} i pusty formularz zwróciłby nic.
 */
public record AllOf(List<Spec> specs) implements Spec {
    public AllOf {
        specs = List.copyOf(specs);
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return specs.stream().allMatch(spec -> spec.isSatisfiedBy(product));
    }
}
