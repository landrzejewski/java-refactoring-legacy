package pl.training.workshop.m7.s06_parameter_object.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;

import pl.training.workshop.m7.s06_parameter_object.Sale;
import pl.training.workshop.m7.s06_parameter_object.SaleKind;

/**
 * Krok 4: „ile dni” i „czy dzień należy do okresu” pochodzą z {@link Period} - Move Function do typu.
 * Dwa różne zapisy zakresu dat okazały się tą samą operacją {@code contains}. Sprawdzenia dat w {@code revenue}
 * i {@code refunds} zostają, a średnia nadal ich nie ma - zachowanie bez zmian.
 */
public class SalesStatistics {
    private final List<Sale> ledger;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public SalesStatistics(List<Sale> ledger) {
        this.ledger = ledger;
    }

    public BigDecimal revenue(String shopId, Period period, String currency) {
        if (period.from().isAfter(period.to())) {
            throw new IllegalArgumentException("from is after to");
        }
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.shopId().equals(shopId) && sale.currency().equals(currency) && sale.kind() == SaleKind.SALE
                    && period.contains(sale.day())) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

    public BigDecimal refunds(String shopId, Period period, String currency) {
        if (period.to().isBefore(period.from())) {
            throw new IllegalArgumentException("from is after to");
        }
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.kind() == SaleKind.REFUND && sale.shopId().equals(shopId) && sale.currency().equals(currency)
                    && period.contains(sale.day())) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

    // brak sprawdzenia from > to: dla odwróconych dat liczba dni wychodzi ujemna
    public BigDecimal averageDailyRevenue(String shopId, Period period, String currency) {
        long days = period.days();
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.shopId().equals(shopId) && sale.currency().equals(currency) && sale.kind() == SaleKind.SALE
                    && period.contains(sale.day())) {
                sum = sum.add(sale.amount());
            }
        }
        return sum.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
    }
}
