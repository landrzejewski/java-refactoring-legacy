package pl.training.exercises.m5.ex07_price_history.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import pl.training.exercises.m5.ex07_price_history.PriceAudit;
import pl.training.exercises.m5.ex07_price_history.PriceHistoryView;

/**
 * Rozwiązanie: historia cen używa {@code TreeMap}, ale nią nie jest. Udostępnia tylko operacje potrzebne
 * klientom, a klasa jest {@code final}.
 *
 * <p>Reguła audytu importu jest teraz zapisana jawnie w {@link #putAll}, a nie wynika z wewnętrznych wywołań JDK.
 */
public final class PriceHistory implements PriceHistoryView {
    private final NavigableMap<LocalDate, BigDecimal> prices = new TreeMap<>();
    private final String sku;
    private final PriceAudit audit;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PriceHistory(String sku, PriceAudit audit) {
        this.sku = sku;
        this.audit = audit;
    }

    @Override
    public BigDecimal put(LocalDate date, BigDecimal price) {
        BigDecimal old = prices.put(date, price);
        audit.changed(sku, date, old, price);
        return old;
    }

    /**
     * Pierwszy import posortowanego cennika (pusta historia, porządek naturalny dat) NIE trafia do audytu - tak
     * działał start, bo {@code TreeMap.putAll} budował wtedy drzewo bez wołania {@code put}. Zachowanie jest
     * przypięte testem. Czy to błąd, decyduje właściciel reguły audytu; zmiana to osobny commit i osobny test.
     * W każdym innym przypadku każda pozycja przechodzi przez {@link #put}.
     */
    @Override
    public void putAll(Map<? extends LocalDate, ? extends BigDecimal> newPrices) {
        if (prices.isEmpty() && newPrices instanceof SortedMap<?, ?> sorted && sorted.comparator() == null) {
            prices.putAll(newPrices);
            return;
        }
        for (Map.Entry<? extends LocalDate, ? extends BigDecimal> entry : newPrices.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public BigDecimal priceOn(LocalDate date) {
        Map.Entry<LocalDate, BigDecimal> entry = prices.floorEntry(date);
        if (entry == null) {
            throw new IllegalArgumentException("no price for " + sku + " on " + date);
        }
        return entry.getValue();
    }

    @Override
    public int size() {
        return prices.size();
    }
}
