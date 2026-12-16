package pl.training.workshop.m9.s01_packagebymodule.start;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.repository.ScreeningRepository;
import pl.training.workshop.m9.s01_packagebymodule.start.service.LoyaltyService;
import pl.training.workshop.m9.s01_packagebymodule.start.service.RepertoireService;
import pl.training.workshop.m9.s01_packagebymodule.start.service.SalesService;

/**
 * Start: pakiety według warstw technicznych (model, repository, service). Widać, jakich technik używa
 * aplikacja, ale nie widać, co robi. Każda zmiana biznesowa dotyka wszystkich trzech pakietów.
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
