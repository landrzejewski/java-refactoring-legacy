package pl.training.workshop.m3.s10_isp.step1;

/**
 * Klient: kasa. Od kroku 1 zależy tylko od roli {@link TicketSales} (Change Signature
 * konstruktora), więc jej fake w teście ma dwie metody zamiast ośmiu. Treść metod bez zmian.
 */
public final class CashDesk {
    private final TicketSales backOffice;

    public CashDesk(TicketSales backOffice) {
        this.backOffice = backOffice;
    }

    public String sell(String title, int seat) {
        return "bilet " + backOffice.sellTicket(title, seat) + ": " + title + ", miejsce " + seat;
    }

    public String refund(String ticketId) {
        return backOffice.refundTicket(ticketId);
    }
}
