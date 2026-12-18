package pl.training.exercises.m6.ex11_scanner_commands;

import java.util.Map;

/**
 * Kontrakt ćwiczenia: skaner magazynowy wysyła kod operacji i parametry, a dostaje tekst do wyświetlenia.
 * Nie zmieniaj go.
 */
public interface ScanStation {
    String scan(String code, Map<String, String> params);
}
