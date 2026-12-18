package pl.training.workshop.m7.s10_god_class.start;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * „Baza danych” starego sklepu: statyczne tabele wierszy {@code Object[]}, wspólne dla całego systemu.
 * Każdy, kto zna indeks kolumny, może czytać i pisać dowolną tabelę - to jest sprzężenie przez wspólną
 * bazę (slajd 9: „Postacie sprzężenia”), niewidoczne w importach.
 *
 * <p>Układ kolumn (znany tylko z tego komentarza i z kodu, który go używa):
 * <ul>
 *   <li>{@code PRODUCTS}: sku -> [sku, name, price (double), category (int: 0 zwykły, 1 elektronika, 2 książka), stock (int)]</li>
 *   <li>{@code CUSTOMERS}: id -> [id, name, email, phone, type (int: 0 zwykły, 1 VIP, 2 firma), ordersCount (int), points (int)]</li>
 *   <li>{@code ORDERS}: id -> [id, customerId, skus (String[]), quantities (int[]), total (double), status (int: 0 nowe,
 *       1 opłacone, 2 wysłane, 3 anulowane), express (boolean), gift (boolean), createdAt (LocalDateTime)]</li>
 *   <li>{@code INVOICES}: numer -> [number, orderId, net (double), vat (double), gross (double)]</li>
 * </ul>
 */
public final class LegacyDb {
    public static final Map<String, Object[]> PRODUCTS = new LinkedHashMap<>();
    public static final Map<String, Object[]> CUSTOMERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> ORDERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> INVOICES = new LinkedHashMap<>();
    public static final List<String> AUDIT = new ArrayList<>();

    private LegacyDb() {
    }

    /** Czyści wszystkie tabele. Używane przez testy - w produkcji nikt tego nie woła. */
    public static void reset() {
        PRODUCTS.clear();
        CUSTOMERS.clear();
        ORDERS.clear();
        INVOICES.clear();
        AUDIT.clear();
    }
}
