package pl.training.exercises.m6.ex12_product_import;

/**
 * Kontrakt ćwiczenia: import produktów z pliku dostawcy. Zwraca podsumowanie {@code "imported N, rejected M"}.
 * Nie zmieniaj go.
 */
public interface ProductImport {
    String importFrom(String content);
}
