package pl.training.workshop.m3.s10_isp.step2;

/**
 * Rola z perspektywy kasy: sprzedaż i zwrot biletu. Dwie metody, bo kasa zawsze używa ich razem.
 * ISP nie znaczy "jedna metoda na interfejs", tylko "jedna spójna rola na klienta".
 * <p>Powstała w kroku 1 przez Extract Interface z {@code CinemaAdminService}.
 */
public interface TicketSales {
    String sellTicket(String title, int seat);

    String refundTicket(String ticketId);
}
