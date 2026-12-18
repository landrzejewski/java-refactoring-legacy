package pl.training.workshop.m3.s10_isp.start;

/**
 * Klient: kasa. Używa tylko {@code sellTicket} i {@code refundTicket}, a zależy od całego
 * {@link CinemaAdminService}.
 */
public final class CashDesk {
    private final CinemaAdminService backOffice;

    public CashDesk(CinemaAdminService backOffice) {
        this.backOffice = backOffice;
    }

    public String sell(String title, int seat) {
        return "bilet " + backOffice.sellTicket(title, seat) + ": " + title + ", miejsce " + seat;
    }

    public String refund(String ticketId) {
        return backOffice.refundTicket(ticketId);
    }
}
