package pl.training.workshop.m9.s05_domainevents.start.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.start.sales.Sales;

/**
 * Program lojalnościowy. Dostaje od sprzedaży sam identyfikator rezerwacji, więc musi do niej wrócić
 * po adres i kwotę ({@code sales.emailOf}, {@code sales.amountOf}). Stąd zależność w obie strony.
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();
    private final Faults faults;
    private Sales sales;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    /** Cykl nie pozwala przekazać Sales w konstruktorze, więc trzeba go dopiąć później. */
    public void connect(Sales sales) {
        this.sales = sales;
    }

    public void awardFor(String bookingId) {
        faults.checkLoyalty();
        points.merge(sales.emailOf(bookingId), sales.amountOf(bookingId) / 10, Integer::sum);
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
