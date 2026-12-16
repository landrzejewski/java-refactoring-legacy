package pl.training.workshop.m9.s02_tableownership.step3.reporting;

import java.util.List;

import pl.training.workshop.m9.s02_tableownership.step3.sales.PaidBooking;
import pl.training.workshop.m9.s02_tableownership.step3.sales.Sales;

/** Raport czyta opublikowane dane sprzedaży. Zmiana kolumn w tabeli bookings już go nie zepsuje. */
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
