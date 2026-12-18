package pl.training.exercises.m9.ex04_returns_layers;

import java.util.List;
import java.util.Map;

/**
 * Kontrakt ćwiczenia: kanał HTTP zgłaszania zwrotów i podgląd zapisanych zwrotów. Nie zmieniaj go.
 *
 * <p>Formularz: {@code order} (numer zamówienia), {@code paid} (zapłacona kwota, np. {@code "129.99"}),
 * {@code days} (dni od doręczenia), {@code reason} ({@code DAMAGED} albo {@code CHANGED_MIND}).
 */
public interface ReturnsApi {
    HttpResponse post(Map<String, String> form);

    /** Zapisane zwroty w kolejności zapisu, np. {@code "ZW-1;ZAM-7;129.99"}. */
    List<String> storedReturns();
}
