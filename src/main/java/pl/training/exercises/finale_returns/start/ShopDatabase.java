package pl.training.exercises.finale_returns.start;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * „Baza danych” sklepu: statyczne tabele w pamięci, wiersz to mapa kolumna -&gt; wartość.
 *
 * <p>Właściciele tabel (ustalenie zespołu, nigdzie dotąd niezapisane):
 * <ul>
 *   <li>{@code ORDERS} należy do modułu {@code orders}. Kolumny: id, email, card, status, deliveredAt,
 *       lines (lista wierszy: sku, quantity, unitPrice, returned).</li>
 *   <li>{@code RETURNS} należy do modułu {@code returns}. Kolumny: id, orderId, sku, quantity, refund, reason.</li>
 *   <li>{@code AUDIT} to wspólny dziennik zdarzeń (tylko dopisywanie).</li>
 * </ul>
 *
 * <p>Każdy, kto zna nazwę kolumny, może czytać i pisać dowolną tabelę. Analiza importów tego nie widzi,
 * bo klasa leży w pakiecie głównym, poza modułami (slajd 9.6).
 */
public final class ShopDatabase {
    public static final Map<String, Map<String, Object>> ORDERS = new LinkedHashMap<>();
    public static final Map<String, Map<String, Object>> RETURNS = new LinkedHashMap<>();
    public static final List<String> AUDIT = new ArrayList<>();

    private ShopDatabase() {
    }

    /** Czyści wszystkie tabele. Używane przez testy. */
    public static void reset() {
        ORDERS.clear();
        RETURNS.clear();
        AUDIT.clear();
    }
}
