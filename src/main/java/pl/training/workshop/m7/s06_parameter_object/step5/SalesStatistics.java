package pl.training.workshop.m7.s06_parameter_object.step5;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;

import pl.training.workshop.m7.s06_parameter_object.Sale;
import pl.training.workshop.m7.s06_parameter_object.SaleKind;

/**
 * Krok 5: metody nie sprawdzają już dat - dostają {@link Period}, którego istnienie gwarantuje poprawność.
 */
public class SalesStatistics {
    private final List<Sale> ledger;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public SalesStatistics(List<Sale> ledger) {
        this.ledger = ledger;
    }

    public BigDecimal revenue(String shopId, Period period, String currency) {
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
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.kind() == SaleKind.REFUND && sale.shopId().equals(shopId) && sale.currency().equals(currency)
                    && period.contains(sale.day())) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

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
