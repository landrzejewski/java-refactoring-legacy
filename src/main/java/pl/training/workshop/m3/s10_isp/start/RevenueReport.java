package pl.training.workshop.m3.s10_isp.start;

/**
 * Klient: raport sprzedaży. Używa tylko {@code dailyRevenue} i {@code ticketsSold}, a zależy od
 * całego {@link CinemaAdminService}.
 */
public final class RevenueReport {
    private final CinemaAdminService backOffice;

    public RevenueReport(CinemaAdminService backOffice) {
        this.backOffice = backOffice;
    }

    public String summary(String title) {
        return title + ": " + backOffice.ticketsSold(title) + " biletow, dzien: "
                + backOffice.dailyRevenue();
    }
}
