package pl.training.workshop.m9.s01_packagebymodule.step1;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.loyalty.LoyaltyService;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.RepertoireService;
import pl.training.workshop.m9.s01_packagebymodule.step1.repertoire.ScreeningRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.sales.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.step1.sales.SalesService;

/**
 * Krok 1 (Move Class): te same klasy w pakietach nazwanych od obszarów biznesu: {@code repertoire},
 * {@code sales}, {@code loyalty}. Ciała metod i składanie aplikacji są takie same jak w start, zmieniły się tylko
 * pakiety i importy.
 *
 * <p>Po co: teraz importy mówią prawdę. Moduł {@code sales} importuje repozytoria dwóch innych modułów, co
 * S01ArchitectureTest pokazuje jako „sales uses loyalty.LoyaltyRepository”. W warstwach taki import był normą,
 * w modułach jest sygnałem, że ktoś sięga do cudzego wnętrza. Naprawa przychodzi w kroku 2.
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
