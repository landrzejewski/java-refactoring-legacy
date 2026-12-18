package pl.training.workshop.m9.s02_tableownership.step2.reporting;

import java.util.List;

import pl.training.workshop.m9.s02_tableownership.step2.sales.PaidBooking;
import pl.training.workshop.m9.s02_tableownership.step2.sales.Sales;

/**
 * Krok 2: raport czyta opublikowane dane sprzedaży ({@code paidBookings}). Zmiana kolumn w tabeli
 * {@code bookings} już go nie zepsuje, a nowy status opłaconej rezerwacji uwzględni właściciel.
 */
public final class Reports {
    private final Sales sales;

    public Reports(Sales sales) {
        this.sales = sales;
    }

    public String revenue() {
        List<PaidBooking> paid = sales.paidBookings();
        int sum = paid.stream().mapToInt(PaidBooking::amount).sum();
        return paid.size() + " paid, revenue " + sum;
    }
}
