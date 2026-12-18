package pl.training.workshop.m7.s06_parameter_object.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

import pl.training.workshop.m7.s06_parameter_object.Sale;
import pl.training.workshop.m7.s06_parameter_object.SaleKind;

/**
 * Krok 3: ostatni klient przełączony, więc przestarzałe sygnatury usunięte (Safe Delete).
 * Okres przejściowy się skończył - dwa równoległe interfejsy nie zostają w kodzie na stałe.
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
                    && !sale.day().isBefore(period.from()) && !sale.day().isAfter(period.to())) {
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
                    && sale.day().compareTo(period.from()) >= 0 && sale.day().compareTo(period.to()) <= 0) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

    // brak sprawdzenia from > to: dla odwróconych dat liczba dni wychodzi ujemna
    public BigDecimal averageDailyRevenue(String shopId, Period period, String currency) {
        long days = ChronoUnit.DAYS.between(period.from(), period.to()) + 1;
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.shopId().equals(shopId) && sale.currency().equals(currency) && sale.kind() == SaleKind.SALE
                    && !sale.day().isBefore(period.from()) && !sale.day().isAfter(period.to())) {
                sum = sum.add(sale.amount());
            }
        }
        return sum.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
    }
}
