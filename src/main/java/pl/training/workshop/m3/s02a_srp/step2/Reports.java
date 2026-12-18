package pl.training.workshop.m3.s02a_srp.step2;

import pl.training.workshop.m3.s02a_srp.BestsellerReport;
import pl.training.workshop.m3.s02a_srp.RevenueReport;

/** Punkt wejścia sceny: raporty dla dwóch aktorów. Nie zmieniaj sygnatur. */
public final class Reports {

    private Reports() {
    }

    /** Raport księgowości. Punkt wejścia używany przez testy. */
    public static RevenueReport forAccounting() {
        return new AccountingRevenue();
    }

    /** Raport działu sprzedaży. Punkt wejścia używany przez testy. */
    public static BestsellerReport forSales() {
        return new BestsellerRanking();
    }
}
