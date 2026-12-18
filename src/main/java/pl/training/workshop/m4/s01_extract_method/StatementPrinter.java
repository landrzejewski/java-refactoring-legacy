package pl.training.workshop.m4.s01_extract_method;

/**
 * Kontrakt sceny: testy drukują zestawienie każdego wariantu (start, step1...) przez ten interfejs.
 * Zwraca {@code "PRINTED"} albo {@code "CANCELLED"}. Nie zmieniaj go.
 */
public interface StatementPrinter {
    String print(Invoice invoice, AuditLog audit);
}
