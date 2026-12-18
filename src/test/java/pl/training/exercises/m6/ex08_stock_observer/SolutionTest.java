package pl.training.exercises.m6.ex08_stock_observer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m6.ex08_stock_observer.solution.StockDecreased;
import pl.training.exercises.m6.ex08_stock_observer.solution.StockLevelService;
import pl.training.exercises.m6.ex08_stock_observer.solution.StockListener;
import pl.training.exercises.m6.ex08_stock_observer.solution.Subscription;

/**
 * Rozwiązanie przechodzi wspólny kontrakt. Dodatkowe testy dotyczą nowego API rejestracji z uchwytem:
 * to rozszerzenie, którego start nie miał (slajd „Kolejność, błędy i czas życia obserwatorów”).
 */
@DisplayName("m6/ex08 solution")
final class SolutionTest extends StockOperationsContractTest {
    @Override
    protected StockOperations newStock(StockRepository stock, PurchasingClient purchasing, StorefrontCache cache,
                                       Mailer mailer) {
        return new pl.training.exercises.m6.ex08_stock_observer.solution.WarehouseAssembly(stock, purchasing, cache,
                mailer).stockLevels();
    }

    @Test
    @DisplayName("obserwator dostaje zdarzenie z produktem, nowym stanem i informacją o niskim stanie")
    void listenerReceivesEvent() {
        List<StockDecreased> events = new ArrayList<>();
        StockLevelService service = new StockLevelService(stock);
        service.subscribe(events::add);
        service.decrease("BOOK-1", 2);
        assertEquals(List.of(new StockDecreased("BOOK-1", 4, true)), events);
    }

    /**
     * Ten sam obserwator zarejestrowany dwa razy (A, B, A). Uchwyt trzeciej rejestracji ma usunąć właśnie ją.
     * Łapie wyrejestrowanie przez {@code listeners.remove(listener)}: usuwa ono pierwsze wystąpienie i daje B, A.
     */
    @Test
    @DisplayName("uchwyt usuwa dokładnie tę jedną rejestrację")
    void cancelRemovesExactlyThatRegistration() {
        StockLevelService service = new StockLevelService(stock);
        StockListener a = event -> log.record("A");
        StockListener b = event -> log.record("B");
        service.subscribe(a);
        service.subscribe(b);
        Subscription third = service.subscribe(a);

        third.cancel();
        service.decrease("MUG-1", 1);

        assertEquals(List.of("save MUG-1 19", "A", "B"), log.events());
    }

    @Test
    @DisplayName("ponowne cancel niczego nie psuje")
    void cancelTwiceIsHarmless() {
        StockLevelService service = new StockLevelService(stock);
        Subscription subscription = service.subscribe(event -> log.record("A"));
        service.subscribe(event -> log.record("B"));
        subscription.cancel();
        subscription.cancel();
        service.decrease("MUG-1", 1);
        assertEquals(List.of("save MUG-1 19", "B"), log.events());
    }
}
