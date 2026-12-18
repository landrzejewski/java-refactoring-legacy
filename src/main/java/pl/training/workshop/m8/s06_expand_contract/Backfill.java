package pl.training.workshop.m8.s06_expand_contract;

/**
 * Uzupełnianie starych wierszy (backfill) - pojawia się w step3. Punkt wejścia: {@code new NameBackfill(table)}.
 */
public interface Backfill {
    /** Przetwarza najwyżej {@code size} wierszy wymagających pracy; zwraca liczbę przetworzonych. */
    int runBatch(int size);

    /** Liczba wierszy, które nadal wymagają przetworzenia - miara postępu. */
    int remaining();
}
