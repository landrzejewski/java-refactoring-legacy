package pl.training.workshop.m3.s10_isp.step1;

import java.math.BigDecimal;

/**
 * Krok 1: Extract Interface trzy razy, po jednej roli na klienta: {@link TicketSales},
 * {@link SalesFigures}, {@link ScreeningSchedule}. Gruby interfejs na razie zostaje jako suma ról i
 * sam deklaruje już tylko {@code updateTicketPrice}.
 * <p>Dzięki temu {@code InMemoryBackOffice} nie wymaga zmian w tym kroku, a klienci przełączają się na
 * węższe typy pojedynczo. Interfejs usuniemy w kroku 2, gdy nikt już od niego nie zależy.
 */
public interface CinemaAdminService extends TicketSales, SalesFigures, ScreeningSchedule {
    void updateTicketPrice(BigDecimal price);
}
