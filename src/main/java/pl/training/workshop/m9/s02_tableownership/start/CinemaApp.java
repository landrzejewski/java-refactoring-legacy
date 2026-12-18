package pl.training.workshop.m9.s02_tableownership.start;

import pl.training.workshop.m9.s02_tableownership.CinemaApi;
import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.start.loyalty.Loyalty;
import pl.training.workshop.m9.s02_tableownership.start.reporting.Reports;
import pl.training.workshop.m9.s02_tableownership.start.sales.Sales;

/**
 * Start: pakiety są już podzielone na moduły i nie mają między sobą ani jednego importu. Test architektury
 * oparty na importach powiedziałby „wszystko w porządku”.
 *
 * <p>Mimo to moduły są mocno sprzężone, bo spotykają się w tabelach wspólnej bazy: wszystkie trzy dostają tę samą
 * {@link Database}. Gdzie patrzeć: kto zmienia {@code bookings} i kto zmienia {@code loyalty_points}. Odpowiedź
 * jest w {@code Sales.pay}, {@code Loyalty.payWithPoints} i {@code Reports.revenue}.
 */
public final class CinemaApp implements CinemaApi {
    private final Database database = new Database();
    private final Sales sales = new Sales(database);
    private final Loyalty loyalty = new Loyalty(database);
    private final Reports reports = new Reports(database);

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
        return loyalty.payWithPoints(bookingId);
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
