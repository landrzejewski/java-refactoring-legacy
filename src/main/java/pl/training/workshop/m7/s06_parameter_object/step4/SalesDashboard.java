package pl.training.workshop.m7.s06_parameter_object.step4;

import java.time.LocalDate;

import pl.training.workshop.m7.s06_parameter_object.SalesPanel;

/**
 * Krok 3: panel tworzy {@link Period} raz, na granicy, i przekazuje go dalej.
 */
public class SalesDashboard implements SalesPanel {
    private final SalesStatistics statistics;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public SalesDashboard(SalesStatistics statistics) {
        this.statistics = statistics;
    }

    @Override
    public String summary(String shopId, LocalDate from, LocalDate to, String currency) {
        Period period = new Period(from, to);
        return "Sklep " + shopId + ", " + from + ".." + to
                + ": przychod " + statistics.revenue(shopId, period, currency) + " " + currency
                + ", zwroty " + statistics.refunds(shopId, period, currency) + " " + currency
                + ", srednio dziennie " + statistics.averageDailyRevenue(shopId, period, currency) + " " + currency;
    }

    @Override
    public String dailyAverage(String shopId, LocalDate from, LocalDate to, String currency) {
        return "srednio dziennie " + statistics.averageDailyRevenue(shopId, new Period(from, to), currency) + " " + currency;
    }
}
