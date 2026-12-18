package pl.training.workshop.m3.s10_isp.step2;

import java.math.BigDecimal;

/**
 * Rola z perspektywy raportu sprzedaży: przychód dnia i liczba biletów na tytuł.
 * <p>Powstała w kroku 1 przez Extract Interface z {@code CinemaAdminService}.
 */
public interface SalesFigures {
    BigDecimal dailyRevenue();

    int ticketsSold(String title);
}
