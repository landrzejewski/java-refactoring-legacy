package pl.training.exercises.m5.ex07_price_history.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m5.ex07_price_history.PriceAudit;
import pl.training.exercises.m5.ex07_price_history.PriceHistoryView;

/**
 * Historia cen produktu: data, od której obowiązuje cena. Dziedziczy po {@code TreeMap}, a każdą zmianę ceny
 * zapisuje w audycie przez nadpisane {@code put}.
 *
 * <p>{@code putAll} nie jest nadpisane. Czy import cennika trafi do audytu, zależy od tego, jak {@code TreeMap}
 * implementuje {@code putAll} - a to szczegół implementacji JDK.
 */
public class PriceHistory extends TreeMap<LocalDate, BigDecimal> implements PriceHistoryView {
    private final String sku;
    private final PriceAudit audit;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PriceHistory(String sku, PriceAudit audit) {
        this.sku = sku;
        this.audit = audit;
    }

    @Override
    public BigDecimal put(LocalDate date, BigDecimal price) {
        BigDecimal old = super.put(date, price);
        audit.changed(sku, date, old, price);
        return old;
    }

    @Override
    public BigDecimal priceOn(LocalDate date) {
        Map.Entry<LocalDate, BigDecimal> entry = floorEntry(date);
        if (entry == null) {
            throw new IllegalArgumentException("no price for " + sku + " on " + date);
        }
        return entry.getValue();
    }
}
