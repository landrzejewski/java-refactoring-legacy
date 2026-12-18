package pl.training.exercises.m6.ex15b_fulfilment_items.solution;

/**
 * Rozwiązanie: hierarchia zapieczętowana. Nowy rodzaj pozycji w {@code permits} to błąd kompilacji
 * w każdym wyrażeniu {@code switch}, które go nie obsługuje.
 */
sealed interface CartItem permits PhysicalProduct, DigitalDownload, ServiceBooking {
    String sku();
}
