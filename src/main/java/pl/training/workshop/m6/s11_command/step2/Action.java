package pl.training.workshop.m6.s11_command.step2;

import java.util.Map;

/**
 * Polecenie (Command): żądanie zamienione w obiekt (slajd 6.11). Interfejs funkcyjny, więc proste polecenie
 * mogłoby być lambdą - osobne klasy mają sens, bo każde ma własne zależności i własne testy.
 */
interface Action {
    String execute(Map<String, String> params);
}
