package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

/**
 * Ogniwo Łańcucha zobowiązań (Chain of Responsibility): sprawdza, czy obsłuży kod. Jeśli nie, terminal pyta
 * następne ogniwo. Kolejność ogniw odtwarza kolejność warunków starego kodu.
 */
interface ScanHandler {
    boolean canHandle(String code);

    String handle(String code, Map<String, String> params);
}
