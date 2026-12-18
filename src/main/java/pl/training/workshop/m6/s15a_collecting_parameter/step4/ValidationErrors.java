package pl.training.workshop.m6.s15a_collecting_parameter.step4;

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

    String summary() {
        return messages.isEmpty() ? "OK" : String.join(", ", messages);
    }
}
