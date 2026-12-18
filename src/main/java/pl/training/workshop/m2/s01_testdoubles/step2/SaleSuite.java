package pl.training.workshop.m2.s01_testdoubles.step2;

import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: spy dla skutku ubocznego.
 *
 * <p>Co się zmieniło względem kroku 1: puste wyrażenie lambda w miejscu wysyłki potwierdzeń zastępuje spy
 * {@link RecordingReceiptSender}. Spy niczego nie wysyła, tylko zapamiętuje adres i treść. Nowa asercja
 * na końcu testu porównuje listę wysłanych potwierdzeń z oczekiwaną.
 *
 * <p>Bez zmian: stuby cennika i płatności, fake repozytorium i asercja na zapisanej sprzedaży.
 * Efekt: zestaw zatrzymuje teraz także brak potwierdzenia.
 *
 * <p>Kompromis: asercja porównuje dokładny tekst maila, więc zmiana jego treści też zmieni test. Tu to
 * pożądane, bo treść potwierdzenia widzi klient. Nadal nikt nie liczy obciążeń karty: to krok 3.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        PriceList priceStub = screeningId -> Money.of("40.00");
        PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
        var salesFake = new InMemorySaleRepository();
        var receiptSpy = new RecordingReceiptSender(); // nowy w tym kroku: spy zamiast pustej lambdy
        TicketSale sale = factory.create(priceStub, paymentStub, salesFake, receiptSpy);

        String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
        // spy podaje fakty, ocenę robi test
        checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
        return checks.failures();
    }
}
