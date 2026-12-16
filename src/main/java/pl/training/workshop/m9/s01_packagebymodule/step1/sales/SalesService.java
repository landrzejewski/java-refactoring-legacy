package pl.training.workshop.m9.s01_packagebymodule.step1.sales;

import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.Screening;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.ScreeningRepository;
import pl.training.workshop.shared.Money;

/** Sprzedaż sama zmienia liczbę wolnych miejsc i sama nalicza punkty, bo każde repozytorium jest publiczne. */
public final class SalesService {
    private final ScreeningRepository screenings;
    private final SaleRepository sales;
    private final LoyaltyRepository loyalty;

    public SalesService(ScreeningRepository screenings, SaleRepository sales, LoyaltyRepository loyalty) {
        this.screenings = screenings;
        this.sales = sales;
        this.loyalty = loyalty;
    }

    public String sell(String screeningId, String email, int tickets) {
        Screening screening = screenings.find(screeningId);
        if (screening == null) {
            return "ERROR: no screening " + screeningId;
        }
        if (screening.freeSeats() < tickets) {
            return "ERROR: only " + screening.freeSeats() + " seats left";
        }
        screenings.save(screening.withFreeSeats(screening.freeSeats() - tickets));
        Money total = screening.price().times(tickets);
        if (tickets >= 10) {
            total = total.minus(total.percent(10));
        }
        sales.add(new Sale(screeningId, email, tickets, total));
        int earned = total.amount().intValue() / 10;
        loyalty.save(email, loyalty.find(email) + earned);
        return "SOLD " + screening.title() + " x" + tickets + " " + total + ", points +" + earned;
    }
}
