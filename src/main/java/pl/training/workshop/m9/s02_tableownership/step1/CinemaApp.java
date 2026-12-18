package pl.training.workshop.m9.s02_tableownership.step1;

import pl.training.workshop.m9.s02_tableownership.CinemaApi;
import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.step1.loyalty.Loyalty;
import pl.training.workshop.m9.s02_tableownership.step1.reporting.Reports;
import pl.training.workshop.m9.s02_tableownership.step1.sales.Sales;

/**
 * Krok 1: do tabeli pisze tylko jej właściciel. Rezerwację opłaca zawsze sprzedaż (także punktami), a punkty
 * zmienia zawsze program lojalnościowy.
 *
 * <p>Co się zmieniło: {@code Sales} dostaje {@code Loyalty} w konstruktorze, więc ukryta zależność przez bazę stała
 * się jawnym importem („sales -> loyalty”). Liczba zależności w kodzie wzrosła z zera do jednej i to jest postęp.
 * Co zostaje: raport nadal czyta tabelę sprzedaży wprost. Tym zajmuje się krok 2.
 */
public final class CinemaApp implements CinemaApi {
    private final Database database = new Database();
    private final Loyalty loyalty = new Loyalty(database);
    private final Sales sales = new Sales(database, loyalty);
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
