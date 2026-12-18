package pl.training.exercises.m6.ex15b_fulfilment_items;

/**
 * Pozycja koszyka w postaci z API. Kontrakt ćwiczenia: nie zmieniaj.
 * Klasy pozycji ({@code PhysicalProduct}, {@code DigitalDownload}, {@code ServiceBooking}) są w każdym wariancie
 * osobno, bo rozwiązanie zapieczętowuje ich hierarchię.
 */
public record CartEntry(EntryKind kind, String sku, int quantity, int unitWeightGrams, boolean atCustomerAddress) {
    public static CartEntry physical(String sku, int quantity, int unitWeightGrams) {
        return new CartEntry(EntryKind.PHYSICAL, sku, quantity, unitWeightGrams, false);
    }

    public static CartEntry digital(String sku) {
        return new CartEntry(EntryKind.DIGITAL, sku, 1, 0, false);
    }

    public static CartEntry service(String sku, boolean atCustomerAddress) {
        return new CartEntry(EntryKind.SERVICE, sku, 1, 0, atCustomerAddress);
    }
}
