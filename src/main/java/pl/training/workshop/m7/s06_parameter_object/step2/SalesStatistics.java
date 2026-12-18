package pl.training.workshop.m7.s06_parameter_object.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import pl.training.workshop.m7.s06_parameter_object.Sale;
import pl.training.workshop.m7.s06_parameter_object.SaleKind;

/**
 * Krok 2: nowe metody przyjmują {@link Period}, a stare sygnatury delegują do nich i są oznaczone
 * {@code @Deprecated}. Ciała przeniesione bez zmian: sprawdzenia dat (i ich brak w średniej) zostają.
 * Ostrzeżenia kompilatora pokazują klientów, których trzeba jeszcze przełączyć.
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

    /** @deprecated okres przejściowy: użyj {@link #revenue(String, Period, String)}. Usunięcie po przełączeniu panelu (do 30.06.2026). */
    @Deprecated
    public BigDecimal revenue(String shopId, LocalDate from, LocalDate to, String currency) {
        return revenue(shopId, new Period(from, to), currency);
    }

    /** @deprecated okres przejściowy: użyj {@link #refunds(String, Period, String)}. Usunięcie do 30.06.2026. */
    @Deprecated
    public BigDecimal refunds(String shopId, LocalDate from, LocalDate to, String currency) {
        return refunds(shopId, new Period(from, to), currency);
    }

    /** @deprecated okres przejściowy: użyj {@link #averageDailyRevenue(String, Period, String)}. Usunięcie do 30.06.2026. */
    @Deprecated
    public BigDecimal averageDailyRevenue(String shopId, LocalDate from, LocalDate to, String currency) {
        return averageDailyRevenue(shopId, new Period(from, to), currency);
    }
}
