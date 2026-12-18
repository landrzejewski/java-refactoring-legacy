package pl.training.workshop.m9.s04_layers;

import java.util.List;

/**
 * Drugi kanał składania zamówień: import pliku CSV. Istnieje dopiero w kroku 4 - to nowa funkcja, a nie
 * refaktoryzacja. Wiersz pliku: {@code klient,linie}, np. {@code "C1,P1:2:19.99;P2:1:5.00"}.
 */
public interface CsvImport {
    /** Wynik dla każdego wiersza: {@code "created ZAM-1 total=39.98"} albo {@code "rejected: <powód>"}. */
    List<String> importCsv(String csv);
}
