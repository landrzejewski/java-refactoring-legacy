package pl.training.workshop.m3.s10_isp.start;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * Start: gruby interfejs "wszystkiego, co umie zaplecze kina": osiem metod. Każdy klient (kasa,
 * raport, tablica seansów) zależy od całości, choć używa dwóch albo trzech metod, a zmianę ceny
 * woła tylko konfiguracja.
 * <p>Dlaczego to boli: zmiana sygnatury metody harmonogramu dotyka kasy (rekompilacja, przegląd,
 * wdrożenie), choć kasa harmonogramu nie używa. Fake w teście kasy musi implementować wszystkie
 * osiem metod, z czego sześć "nie dotyczy" (zobacz {@code S10ClientFakeTest}). Druga implementacja,
 * na przykład zaplecze tylko do odczytu, musiałaby rzucać {@code UnsupportedOperationException} w
 * połowie metod, czyli łamać LSP (scena s09).
 * <p>Gdzie patrzeć: wypisz dla każdego klienta metody, które naprawdę woła.
 */
public interface CinemaAdminService {
    String sellTicket(String title, int seat);

    String refundTicket(String ticketId);

    BigDecimal dailyRevenue();

    int ticketsSold(String title);

    void scheduleScreening(String title, LocalTime start);

    void cancelScreening(String title);

    List<String> screenings();

    void updateTicketPrice(BigDecimal price);
}
