package pl.training.workshop.m6.s15a_collecting_parameter.step1;

import java.util.ArrayList;
import java.util.List;

/**
 * Parametr zbierający (Collecting Parameter, K. Beck): obiekt przekazywany do kolejnych metod, z których każda
 * dopisuje swoją część wyniku. Format wyniku (separator, "OK") jest teraz w jednym miejscu: {@link #summary()}.
 *
 * <p>Właścicielem obiektu jest metoda, która go tworzy ({@code validate}). Nowy obiekt na każde wywołanie:
 * pole w walidatorze zbierałoby błędy z poprzednich zamówień.
 */
final class ValidationErrors {
    private final List<String> messages = new ArrayList<>();

    void add(String message) {
        messages.add(message);
    }

    /**
     * Most na czas przejścia: przyjmuje fragment w starym formacie {@code "a, b, "} i obcina końcowy separator,
     * tak jak robił to {@code substring} w {@code validate}. Usuwany w kroku 4, gdy nikt już nie zwraca fragmentów.
     */
    void addFragment(String fragment) {
        if (!fragment.isEmpty()) {
            add(fragment.substring(0, fragment.length() - 2));
        }
    }

    String summary() {
        return messages.isEmpty() ? "OK" : String.join(", ", messages);
    }
}
