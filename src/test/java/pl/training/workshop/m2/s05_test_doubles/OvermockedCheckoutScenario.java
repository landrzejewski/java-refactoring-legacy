package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;

/**
 * Przemockowany test w stylu spotykanym w legacy (slajd 2.5, „Nadmiar mocków a odporność testów na
 * refaktoryzację”): KAŻDY współpracownik jest mockiem z zapisaną kolejnością wywołań, a wynik nie jest
 * sprawdzany. Test powtarza strukturę implementacji start:
 * <ul>
 *   <li>pęka po każdej zmianie podziału pracy, także poprawnej (krok 1: stawka pobierana na pozycję,
 *       krok 2: bez ponownego odczytu z repozytorium) - fałszywe alarmy;</li>
 *   <li>mock repozytorium przyjmie dowolne zamówienie, więc zapis błędnej kwoty przejdzie
 *       ({@code OvermockedBlindSpotTest}).</li>
 * </ul>
 */
final class OvermockedCheckoutScenario {
    private OvermockedCheckoutScenario() {
    }

    static void run(CheckoutContractTest.CheckoutFactory factory) {
        run(factory, "rateFor PL", "charge 4111 123.00", "nextId", "save", "find ZAM-1", "send jan@example.com");
    }

    /** Ten sam test z inną listą oczekiwanych wywołań - np. „poprawiony” po kroku 1 (dwa odczyty stawki). */
    static void run(CheckoutContractTest.CheckoutFactory factory, String... expectedCalls) {
        var calls = new StrictExpectations(expectedCalls);
        TaxRates rates = country -> {
            calls.called("rateFor " + country);
            return new BigDecimal("0.23");
        };
        OrderRepository orders = new OrderRepository() {
            @Override
            public OrderId nextId() {
                calls.called("nextId");
                return new OrderId("ZAM-1");
            }

            @Override
            public void save(Order order) {
                calls.called("save");                       // przyjmuje dowolne zamówienie
            }

            @Override
            public Order find(OrderId id) {
                calls.called("find " + id.value());
                return new Order(id, "jan@example.com", new BigDecimal("123.00"));
            }
        };
        MailSender mails = (to, subject, body) -> calls.called("send " + to);
        PaymentGateway payments = (card, amount) -> calls.called("charge " + card + " " + amount);

        factory.create(rates, orders, mails, payments).checkout(CheckoutContractTest.CART, "4111", "jan@example.com");

        calls.verifyAllCalled();
    }
}
