package pl.training.workshop.m6.s18_collectingparameter.step3;

import java.util.ArrayList;
import java.util.List;

/**
 * Krok 3: wąski parametr zbierający - można tylko dopisać ostrzeżenie i odczytać podsumowanie.
 *
 * <p>Ta klasa zastępuje gołą {@code List<String>} z kroku 2 (w języku Fowlera: Encapsulate
 * Collection i Replace Primitive with Object). Metody pomocnicze nie mogą niczego usunąć,
 * wyczyścić ani przestawić, bo lista {@code items} nie wychodzi na zewnątrz. Format wyniku
 * ("OK" albo ostrzeżenia rozdzielone {@code "; "}) jest zapisany tylko tutaj.
 *
 * <p>Klasa jest jednorazowa i nie jest bezpieczna wątkowo: jeden obiekt na jedno wywołanie
 * {@code validate}.
 */
public final class Warnings {
    private final List<String> items = new ArrayList<>();

    public void add(String warning) {
        items.add(warning);
    }

    public String summary() {
        return items.isEmpty() ? "OK" : String.join("; ", items);
    }
}
