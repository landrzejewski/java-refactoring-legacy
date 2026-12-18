package pl.training.workshop.m6.s11_command;

import java.util.Map;

/**
 * Kontrakt sceny: punkt wejścia panelu zaplecza. Żądanie to nazwa akcji i parametry z formularza,
 * odpowiedź to tekst pokazywany operatorowi. Nie zmieniaj go.
 */
public interface BackOffice {
    String handle(String action, Map<String, String> params);
}
