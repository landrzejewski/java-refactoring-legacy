package pl.training.workshop.m2.s01_testdoubles.step1;

import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: stuby podają dane wejściowe, a fake przechowuje wynik. Test sprawdza, co zostało zapisane,
 * a nie jak kod do tego doszedł. Nie widzi jednak skutków poza repozytorium.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        PriceList priceStub = screeningId -> Money.of("40.00");
        PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
        var salesFake = new InMemorySaleRepository();
        TicketSale sale = factory.create(priceStub, paymentStub, salesFake, (email, text) -> {
        });

        String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
        return checks.failures();
    }
}
