package pl.training.workshop.m9.s01_packagebymodule.step3.sales;

import pl.training.workshop.m9.s01_packagebymodule.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step3.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step3.repertoire.ScreeningOffer;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: jedyna publiczna klasa sprzedaży. Treść {@code sell} jest taka sama jak w kroku 2, zmieniło się tylko
 * to, że {@code SaleRepository} powstaje wewnątrz modułu, a nie w {@code CinemaApp}.
 */
public final class Sales {
    private final Repertoire repertoire;
    private final Loyalty loyalty;
    private final SaleRepository sales = new SaleRepository();

    public Sales(Repertoire repertoire, Loyalty loyalty) {
        this.repertoire = repertoire;
        this.loyalty = loyalty;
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
