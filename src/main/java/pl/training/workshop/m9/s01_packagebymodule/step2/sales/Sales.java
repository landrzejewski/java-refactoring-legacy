package pl.training.workshop.m9.s01_packagebymodule.step2.sales;

import pl.training.workshop.m9.s01_packagebymodule.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.ScreeningOffer;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: publiczne API sprzedaży (dawny {@code SalesService}). Zna sąsiadów tylko przez ich API:
 * {@code repertoire.offer}, {@code repertoire.takeSeats} i {@code loyalty.award}. Komunikaty i kolejność
 * zdarzeń są takie same jak w start.
 */
public final class Sales {
    private final Repertoire repertoire;
    private final Loyalty loyalty;
    private final SaleRepository sales;

    public Sales(Repertoire repertoire, Loyalty loyalty, SaleRepository sales) {
        this.repertoire = repertoire;
        this.loyalty = loyalty;
        this.sales = sales;
    }

    public String sell(String screeningId, String email, int tickets) {
        ScreeningOffer offer = repertoire.offer(screeningId);
        if (offer == null) {
            return "ERROR: no screening " + screeningId;
        }
        if (offer.freeSeats() < tickets) {
            return "ERROR: only " + offer.freeSeats() + " seats left";
        }
        // było: screenings.save(screening.withFreeSeats(...)), czyli zmiana cudzych danych
        repertoire.takeSeats(screeningId, tickets);
        Money total = offer.price().times(tickets);
        if (tickets >= 10) {
            total = total.minus(total.percent(10));
        }
        sales.add(new Sale(screeningId, email, tickets, total));
        // było: reguła punktów i zapis do LoyaltyRepository wprost w sprzedaży
        int earned = loyalty.award(email, total);
        return "SOLD " + offer.title() + " x" + tickets + " " + total + ", points +" + earned;
    }
}
