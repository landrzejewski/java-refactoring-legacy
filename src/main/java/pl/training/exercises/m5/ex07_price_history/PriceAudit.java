package pl.training.exercises.m5.ex07_price_history;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dziennik audytu cen (wymóg UOKiK: historia obniżek). W testach zapisuje wpisy w dzienniku zdarzeń. */
public interface PriceAudit {
    void changed(String sku, LocalDate date, BigDecimal oldPrice, BigDecimal newPrice);
}
