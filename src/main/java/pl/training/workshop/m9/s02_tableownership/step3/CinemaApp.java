package pl.training.workshop.m9.s02_tableownership.step3;

import pl.training.workshop.m9.s02_tableownership.CinemaApi;
import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s02_tableownership.step3.reporting.Reports;
import pl.training.workshop.m9.s02_tableownership.step3.sales.Sales;

/**
 * Krok 3 (rozwiązanie): nadal jedna baza, ale każdy moduł dostaje tylko swój {@link Schema}. Uprawnienia
 * przydziela jedno miejsce składania aplikacji. Próba użycia cudzej tabeli kończy się wyjątkiem od razu, a nie
 * dopiero na przeglądzie kodu.
 *
 * <p>Raport nie dostaje schematu wcale: nie ma własnych tabel, a dane bierze od sprzedaży.
 */
public final class CinemaApp implements CinemaApi {
    private final Database database = new Database();
    private final Loyalty loyalty = new Loyalty(new Schema(database, "loyalty", "loyalty_points"));
    private final Sales sales = new Sales(new Schema(database, "sales", "bookings"), loyalty);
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
