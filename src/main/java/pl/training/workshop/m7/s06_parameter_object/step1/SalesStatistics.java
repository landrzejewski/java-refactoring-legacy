package pl.training.workshop.m7.s06_parameter_object.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import pl.training.workshop.m7.s06_parameter_object.Sale;
import pl.training.workshop.m7.s06_parameter_object.SaleKind;

/**
 * Statystyki sprzedaży sklepu. Każda metoda przyjmuje ten sam zlepek: sklep, data od, data do, waluta.
 * {@code shopId} i {@code currency} to dwa {@code String}-i obok siebie: zamiana kompiluje się bez błędu.
 * Sprawdzenie dat jest powtórzone w dwóch metodach (różnym zapisem) i pominięte w trzeciej, a „czy dzień
 * należy do okresu” i „ile dni ma okres” są rozsiane po metodach.
 */
public class SalesStatistics {
    private final List<Sale> ledger;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public SalesStatistics(List<Sale> ledger) {
        this.ledger = ledger;
    }

    public BigDecimal revenue(String shopId, LocalDate from, LocalDate to, String currency) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from is after to");
        }
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.shopId().equals(shopId) && sale.currency().equals(currency) && sale.kind() == SaleKind.SALE
                    && !sale.day().isBefore(from) && !sale.day().isAfter(to)) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

    public BigDecimal refunds(String shopId, LocalDate from, LocalDate to, String currency) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("from is after to");
        }
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.kind() == SaleKind.REFUND && sale.shopId().equals(shopId) && sale.currency().equals(currency)
                    && sale.day().compareTo(from) >= 0 && sale.day().compareTo(to) <= 0) {
                sum = sum.add(sale.amount());
            }
        }
        return sum;
    }

    // brak sprawdzenia from > to: dla odwróconych dat liczba dni wychodzi ujemna
    public BigDecimal averageDailyRevenue(String shopId, LocalDate from, LocalDate to, String currency) {
        long days = ChronoUnit.DAYS.between(from, to) + 1;
        BigDecimal sum = new BigDecimal("0.00");
        for (Sale sale : ledger) {
            if (sale.shopId().equals(shopId) && sale.currency().equals(currency) && sale.kind() == SaleKind.SALE
                    && !sale.day().isBefore(from) && !sale.day().isAfter(to)) {
                sum = sum.add(sale.amount());
            }
        }
        return sum.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
    }
}
