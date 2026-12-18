package pl.training.exercises.m6.ex08_stock_observer.solution;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.training.exercises.m6.ex08_stock_observer.StockOperations;
import pl.training.exercises.m6.ex08_stock_observer.StockRepository;

/**
 * Podmiot: zmienia stan i publikuje zdarzenie. Nie zna witryny, zakupów ani poczty.
 *
 * <p>Semantyka jak w starym kodzie: obserwatorzy w kolejności rejestracji, w tym samym wątku, a wyjątek
 * jednego zatrzymuje następnych.
 */
public class StockLevelService implements StockOperations {
    private static final int LOW_STOCK = 5;

    private final StockRepository stock;
    // każda rejestracja to osobny obiekt: uchwyt usuwa ją po tożsamości, a nie po equals obserwatora
    private final List<Registration> registrations = new CopyOnWriteArrayList<>();

    public StockLevelService(StockRepository stock) {
        this.stock = stock;
    }

    public Subscription subscribe(StockListener listener) {
        Registration registration = new Registration(listener);
        registrations.add(registration);
        return registration;
    }

    @Override
    public void decrease(String sku, int quantity) {
        int level = stock.level(sku) - quantity;
        if (level < 0) {
            throw new IllegalStateException("not enough stock for " + sku);
        }
        stock.save(sku, level);
        var event = new StockDecreased(sku, level, level < LOW_STOCK);
        for (Registration registration : registrations) {
            registration.listener.onDecreased(event);
        }
    }

    private final class Registration implements Subscription {
        private final StockListener listener;

        private Registration(StockListener listener) {
            this.listener = listener;
        }

        @Override
        public void cancel() {
            registrations.remove(this);
        }
    }
}
