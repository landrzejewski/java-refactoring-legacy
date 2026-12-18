package pl.training.workshop.m2.s07_characterization;

/** Pozycja: indeks towaru i liczba sztuk ({@code item("A-100", 10)} ze slajdu 2.7). Nie zmieniaj. */
public record Item(String sku, int quantity) {
    public static Item item(String sku, int quantity) {
        return new Item(sku, quantity);
    }
}
