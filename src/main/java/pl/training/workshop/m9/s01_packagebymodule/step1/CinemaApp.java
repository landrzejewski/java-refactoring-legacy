package pl.training.workshop.m9.s01_packagebymodule.step1;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyService;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.RepertoireService;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.ScreeningRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.sales.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.sales.SalesService;

/**
 * Krok 1: te same klasy w pakietach nazwanych od obszarów biznesu (Move Class). Kod metod bez zmian.
 * Teraz widać prawdziwy problem: sprzedaż sięga do repozytoriów dwóch innych modułów.
 */
public final class CinemaApp implements CinemaApi {
    private final RepertoireService repertoire;
    private final SalesService sales;
    private final LoyaltyService loyalty;

    public CinemaApp() {
        var screenings = new ScreeningRepository();
        var points = new LoyaltyRepository();
        repertoire = new RepertoireService(screenings);
        sales = new SalesService(screenings, new SaleRepository(), points);
        loyalty = new LoyaltyService(points);
    }

    @Override
    public String repertoire() {
        return repertoire.listing();
    }

    @Override
    public String sell(String screeningId, String email, int tickets) {
        return sales.sell(screeningId, email, tickets);
    }

    @Override
    public int points(String email) {
        return loyalty.points(email);
    }
}
