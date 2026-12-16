package pl.training.workshop.m2.s01_testdoubles.step3;

import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): stub dla ceny, fake dla zapisu, spy dla potwierdzeń i jeden mock dla płatności.
 * Rolę obiektu zastępczego wybieramy osobno dla każdego współpracownika.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        PriceList priceStub = screeningId -> Money.of("40.00");
        var paymentMock = new ExpectingPaymentGateway("4111", Money.of("80.00"), checks);
        var salesFake = new InMemorySaleRepository();
        var receiptSpy = new RecordingReceiptSender();
        TicketSale sale = factory.create(priceStub, paymentMock, salesFake, receiptSpy);

        String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
        checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
        paymentMock.verify();
        return checks.failures();
    }
}
