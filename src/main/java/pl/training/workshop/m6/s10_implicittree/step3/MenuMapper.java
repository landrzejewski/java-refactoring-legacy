package pl.training.workshop.m6.s10_implicittree.step3;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: bez zmian - mapper (konwerter) starego formatu - zagnieżdżonych list - na jawny Kompozyt.
 *
 * <p>Stary format zostaje formatem wejściowym (trwałym), a mapper jest jedynym miejscem,
 * które go rozumie. Dla danych, których nie da się wiernie odwzorować, zgłasza błąd zamiast
 * je pomijać, i to z tymi samymi komunikatami co start - to też obserwowalne zachowanie.
 *
 * <p>Różnica wobec start: mapper sprawdza całe drzewo, zanim cokolwiek zostanie policzone
 * albo wydrukowane. Dlatego pusta lista przekazana wprost do {@code render} daje
 * „combo needs a name”, a start rzucał tam wyjątek indeksu (scena tego nie testuje, bo test
 * woła najpierw {@code price}).
 */
public final class MenuMapper {
    private MenuMapper() {
    }

    public static Combo fromNested(List<?> combo) {
        if (combo.isEmpty() || !(combo.getFirst() instanceof String name)) {
            throw new IllegalArgumentException("combo needs a name");
        }
        List<MenuItem> items = new ArrayList<>();
        for (Object element : combo.subList(1, combo.size())) {
            items.add(switch (element) {
                case String product -> product(product);
                case List<?> nested -> fromNested(nested);
                // case null: switch z wzorcami bez niego rzuciłby NullPointerException,
                // a start dla null zgłaszał "unsupported element: null".
                case null, default -> throw new IllegalArgumentException("unsupported element: " + element);
            });
        }
        return new Combo(name, items);
    }

    private static Product product(String text) {
        if (!text.contains("=")) {
            throw new IllegalArgumentException("product needs a price: " + text);
        }
        int separator = text.indexOf('=');
        return new Product(text.substring(0, separator), Money.of(text.substring(separator + 1)));
    }
}
