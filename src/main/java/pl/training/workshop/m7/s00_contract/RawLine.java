package pl.training.workshop.m7.s00_contract;

/**
 * Surowa linia zamówienia hurtowego, wczytana z pliku albo formularza. Cena jednostkowa jest w {@code double},
 * bo tak działa stary system (ceny śrub i podkładek mają trzy miejsca po przecinku). Nie zmieniaj.
 */
public record RawLine(String sku, int quantity, double unitPrice) {
}
