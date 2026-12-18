package pl.training.workshop.m2.s01_testdoubles.step1;

import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: stub dla danych, fake dla stanu (weryfikacja stanu zamiast weryfikacji zachowania).
 *
 * <p>Co się zmieniło względem start:
 * <ul>
 *   <li>cennik i bramka płatności są stubami: wyrażenie lambda zwraca stałą wartość i niczego nie zapisuje;</li>
 *   <li>repozytorium zastępuje fake {@link InMemorySaleRepository}, który naprawdę przechowuje sprzedaż;</li>
 *   <li>znika lista {@code calls}; jedyna asercja porównuje zapisany rekord {@code Sale}, łącznie z kwotą.</li>
 * </ul>
 *
 * <p>Bez zmian: kod produkcyjny {@code TicketSale} i dane wejściowe sprzedaży. Efekt: nieszkodliwa
 * refaktoryzacja (cena czytana dwa razy) przechodzi, a zła kwota zostaje zatrzymana.
 *
 * <p>Koszt: test przestał widzieć skutki, które nie trafiają do repozytorium. Pusty odbiorca potwierdzeń
 * połknie brak maila, a stub płatności nie policzy obciążeń. To zostaje na kroki 2 i 3.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        PriceList priceStub = screeningId -> Money.of("40.00"); // stub: tylko podaje dane
        PaymentGateway paymentStub = (card, amount) -> "AUTH-7";
        var salesFake = new InMemorySaleRepository(); // fake: działa naprawdę, test pyta go o stan
        TicketSale sale = factory.create(priceStub, paymentStub, salesFake, (email, text) -> { // nikt nie patrzy
        });

        String saleId = sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        // pytamy o wynik, a nie o drogę do niego: rekord porównuje się po wartości
        checks.equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.of("80.00"), "AUTH-7"), salesFake.find(saleId));
        return checks.failures();
    }
}
