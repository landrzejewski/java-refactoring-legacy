package pl.training.workshop.m9.s01_packagebymodule.start;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.ScreeningRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.service.LoyaltyService;
import pl.training.workshop.m9.s01_packagebymodule.start.service.RepertoireService;
import pl.training.workshop.m9.s01_packagebymodule.start.service.SalesService;

/**
 * Start: pakiety według warstw technicznych ({@code model}, {@code repository}, {@code service}). Z nazw pakietów
 * widać, jakich technik używa aplikacja, ale nie widać, co robi: repertuar, sprzedaż i program lojalnościowy są
 * rozsmarowane po wszystkich trzech pakietach.
 *
 * <p>Gdzie patrzeć: konstruktor przekazuje {@code SalesService} repozytoria dwóch innych obszarów. Każda zmiana
 * biznesowa (np. nowa reguła punktów) dotyka kilku pakietów, a mapa zależności {@code service -> repository -> model}
 * wygląda porządnie, choć nic nie mówi o tym, kto od kogo naprawdę zależy.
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
