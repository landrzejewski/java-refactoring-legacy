package pl.training.exercises.m6.ex08_stock_observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Skutki zmniejszenia stanu i ich kolejność. Wspólne dla start (Twój kod) i solution.
 * Niski stan to poniżej 5 sztuk: wtedy domówienie 50 sztuk i mail do magazyniera.
 */
abstract class StockOperationsContractTest {
    protected final EventLog log = new EventLog();
    private final Map<String, Integer> levels = new HashMap<>();
    private boolean purchasingDown;

    protected final StockRepository stock = new StockRepository() {
        @Override
        public int level(String sku) {
            return levels.get(sku);
        }

        @Override
        public void save(String sku, int level) {
            levels.put(sku, level);
            log.record("save " + sku + " " + level);
        }
    };
    private final PurchasingClient purchasing = (sku, quantity) -> {
        if (purchasingDown) {
            throw new IllegalStateException("purchasing unavailable");
        }
        log.record("reorder " + sku + " " + quantity);
    };
    private final StorefrontCache cache = sku -> log.record("evict " + sku);
    private final Mailer mailer = (to, text) -> log.record("mail " + to + ": " + text);

    /** Hook wariantu: serwis złożony przez korzeń kompozycji {@code WarehouseAssembly}. */
    protected abstract StockOperations newStock(StockRepository stock, PurchasingClient purchasing,
                                                StorefrontCache cache, Mailer mailer);

    private StockOperations stockLevels() {
        return newStock(stock, purchasing, cache, mailer);
    }

    @BeforeEach
    void stockUp() {
        levels.put("MUG-1", 20);
        levels.put("BOOK-1", 6);
    }

    @Test
    @DisplayName("zwykła zmiana: zapis i odświeżenie witryny, bez domówienia")
    void normalDecrease() {
        stockLevels().decrease("MUG-1", 5);
        assertEquals(List.of("save MUG-1 15", "evict MUG-1"), log.events());
    }

    /** Łapie rejestrację obserwatorów w innej kolejności niż dotychczasowe wywołania. */
    @Test
    @DisplayName("niski stan: zapis, witryna, domówienie, mail - w tej kolejności")
    void lowStockInLegacyOrder() {
        stockLevels().decrease("BOOK-1", 2);
        assertEquals(List.of("save BOOK-1 4", "evict BOOK-1", "reorder BOOK-1 50",
                "mail magazyn@shop.example: Niski stan BOOK-1: 4"), log.events());
    }

    /** Łapie {@code <=} zamiast {@code <} przy przenoszeniu reguły niskiego stanu do zdarzenia albo obserwatora. */
    @Test
    @DisplayName("dokładnie 5 sztuk to jeszcze nie niski stan")
    void fiveIsNotLow() {
        stockLevels().decrease("BOOK-1", 1);
        assertEquals(List.of("save BOOK-1 5", "evict BOOK-1"), log.events());
    }

    @Test
    @DisplayName("za mało towaru: wyjątek i żadnych skutków")
    void notEnoughStock() {
        var error = assertThrows(IllegalStateException.class, () -> stockLevels().decrease("BOOK-1", 7));
        assertEquals("not enough stock for BOOK-1", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    /** Wyjątek obserwatora zatrzymuje następnych. Łapie pętlę powiadamiania z {@code try/catch}. */
    @Test
    @DisplayName("awaria zakupów: stan zapisany, witryna odświeżona, maila nie ma, wyjątek dociera do klienta")
    void purchasingFailureStopsMail() {
        purchasingDown = true;
        assertThrows(IllegalStateException.class, () -> stockLevels().decrease("BOOK-1", 2));
        assertEquals(List.of("save BOOK-1 4", "evict BOOK-1"), log.events());
    }
}
