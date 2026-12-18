package pl.training.workshop.m9.s01_packagebymodule.step2;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step2.loyalty.LoyaltyRepository;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step2.repertoire.ScreeningRepository;
import pl.training.workshop.m9.s01_packagebymodule.step2.sales.SaleRepository;
import pl.training.workshop.m9.s01_packagebymodule.step2.sales.Sales;

/**
 * Krok 2: każdy moduł ma jedną publiczną klasę wejściową: {@code Repertoire}, {@code Sales}, {@code Loyalty}
 * (Rename Class z dawnych serwisów). Sprzedaż prosi sąsiadów o wykonanie operacji, zamiast zmieniać ich dane.
 *
 * <p>Co zostaje: repozytoria są nadal publiczne i tworzy je {@code CinemaApp}, więc nic poza dobrą wolą nie
 * broni dostępu do nich. To zadanie kroku 3.
 */
public final class CinemaApp implements CinemaApi {
    private final Repertoire repertoire = new Repertoire(new ScreeningRepository());
    private final Loyalty loyalty = new Loyalty(new LoyaltyRepository());
    private final Sales sales = new Sales(repertoire, loyalty, new SaleRepository());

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
