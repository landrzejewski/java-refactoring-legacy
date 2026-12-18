package pl.training.exercises.m3.ex04_returns_use_case;

import java.util.Map;

/**
 * Kontrakt ćwiczenia: {@code POST /returns}. Parametry: {@code order}, {@code price}, {@code quantity},
 * {@code opened} ("true"/"false"), {@code address}. Odpowiedź: {@code "202 R<id> refund <kwota> pickup <zlecenie>"}.
 * Nie zmieniaj.
 */
public interface ReturnsEndpoint {
    String doPost(Map<String, String> params);
}
