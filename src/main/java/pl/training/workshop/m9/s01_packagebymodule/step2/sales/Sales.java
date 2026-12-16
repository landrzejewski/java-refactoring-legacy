package pl.training.workshop.m9.s01_packagebymodule.step2.sales;

import pl.training.workshop.m9.s01_packagebymodule.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.ScreeningOffer;
import pl.training.workshop.shared.Money;

/** Publiczne API sprzedaży. Zna sąsiadów tylko przez ich API. */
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
        repertoire.takeSeats(screeningId, tickets);
        Money total = offer.price().times(tickets);
        if (tickets >= 10) {
            total = total.minus(total.percent(10));
        }
        sales.add(new Sale(screeningId, email, tickets, total));
        int earned = loyalty.award(email, total);
        return "SOLD " + offer.title() + " x" + tickets + " " + total + ", points +" + earned;
    }
}
