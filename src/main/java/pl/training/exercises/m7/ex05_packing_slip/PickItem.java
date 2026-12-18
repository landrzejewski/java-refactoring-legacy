package pl.training.exercises.m7.ex05_packing_slip;

/**
 * Pozycja do skompletowania: SKU, strefa magazynu (regał A, B, C...) i liczba sztuk. Pozycje przychodzą
 * z zamówienia i bywają niepełne: {@code null}, brak strefy, zero sztuk. Kontrakt ćwiczenia - nie zmieniaj.
 */
public record PickItem(String sku, String zone, int quantity) {
}
