package pl.training.workshop.m9.s02_tableownership.step2;

import pl.training.workshop.m9.s02_tableownership.CinemaApi;
import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s02_tableownership.step2.reporting.Reports;
import pl.training.workshop.m9.s02_tableownership.step2.sales.Sales;

/**
 * Krok 2: także odczyt idzie przez właściciela. Raport dostaje od sprzedaży gotowe rekordy {@code PaidBooking},
 * więc nie zna nazw kolumn ani statusów. Każdą tabelę zna już tylko jeden moduł.
 *
 * <p>Co zostaje: granica jest umową. Każdy moduł dostaje całą {@link Database} i nadal może sięgnąć do cudzej tabeli.
 * Krok 3 zamienia tę umowę w błąd przy pierwszym użyciu.
 */
public final class CinemaApp implements CinemaApi {
    private final Database database = new Database();
    private final Loyalty loyalty = new Loyalty(database);
    private final Sales sales = new Sales(database, loyalty);
    private final Reports reports = new Reports(sales);

    @Override
    public String book(String email, int amount) {
        return sales.book(email, amount);
    }

    @Override
    public String pay(String bookingId) {
        return sales.pay(bookingId);
    }

    @Override
    public String payWithPoints(String bookingId) {
        return sales.payWithPoints(bookingId);
    }

    @Override
    public int points(String email) {
        return loyalty.points(email);
    }

    @Override
    public String revenueReport() {
        return reports.revenue();
    }
}
