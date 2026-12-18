package pl.training.workshop.m7.s06_parameter_object.step1;

import java.time.LocalDate;

import pl.training.workshop.m7.s06_parameter_object.SalesPanel;

/**
 * Panel sprzedaży - jedyny klient statystyk. Przekazuje zlepek dalej trzy razy.
 */
public class SalesDashboard implements SalesPanel {
    private final SalesStatistics statistics;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public SalesDashboard(SalesStatistics statistics) {
        this.statistics = statistics;
    }

    @Override
    public String summary(String shopId, LocalDate from, LocalDate to, String currency) {
        return "Sklep " + shopId + ", " + from + ".." + to
                + ": przychod " + statistics.revenue(shopId, from, to, currency) + " " + currency
                + ", zwroty " + statistics.refunds(shopId, from, to, currency) + " " + currency
                + ", srednio dziennie " + statistics.averageDailyRevenue(shopId, from, to, currency) + " " + currency;
    }

    @Override
    public String dailyAverage(String shopId, LocalDate from, LocalDate to, String currency) {
        return "srednio dziennie " + statistics.averageDailyRevenue(shopId, from, to, currency) + " " + currency;
    }
}
