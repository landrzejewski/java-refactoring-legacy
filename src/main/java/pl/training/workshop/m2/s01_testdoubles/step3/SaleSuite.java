package pl.training.workshop.m2.s01_testdoubles.step3;

import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): mock tylko tam, gdzie przebieg rozmowy jest kontraktem.
 *
 * <p>Co się zmieniło względem kroku 2: stub płatności zastępuje mock {@link ExpectingPaymentGateway}.
 * Mock od początku zna oczekiwaną kartę i kwotę, sprawdza je przy każdym wywołaniu, a {@code verify()}
 * na końcu wymaga dokładnie jednego obciążenia.
 *
 * <p>Bez zmian: stub cennika, fake repozytorium, spy potwierdzeń i ich asercje.
 *
 * <p>Wynik: cztery współpracowniki, cztery role dobrane do tego, co test ma sprawdzić. Cennik tylko
 * podaje dane (stub), więc liczba jego odczytów nie jest sprawdzana. Repozytorium przechowuje wynik (fake).
 * Potwierdzenie jest skutkiem, który trzeba zobaczyć (spy). Płatność ma ścisły protokół: drugie obciążenie
 * to prawdziwe pieniądze klienta (mock). Zestaw zatrzymuje wszystkie trzy błędy i przepuszcza refaktoryzację.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        PriceList priceStub = screeningId -> Money.of("40.00");
        var paymentMock = new ExpectingPaymentGateway("4111", Money.of("80.00"), checks); // nowy: mock płatności
        var salesFake = new InMemorySaleRepository();
        var receiptSpy = new RecordingReceiptSender();
        TicketSale sale = factory.create(priceStub, paymentMock, salesFake, receiptSpy);

        String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
        checks.equal("potwierdzenie", List.of("anna@kino.pl: Sprzedaz S1: 80.00"), receiptSpy.sent());
        paymentMock.verify(); // bez tego wywołania mock nie sprawdzi liczby obciążeń
        return checks.failures();
    }
}
