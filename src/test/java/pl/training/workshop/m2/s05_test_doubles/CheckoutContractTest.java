package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Testy finalizacji z obiektami zastępczymi w rolach ze slajdu 2.5. Rola wynika z użycia w teście:
 * <ul>
 *   <li>{@link TaxRates} - stub (dostarcza dane wejściowe),</li>
 *   <li>{@link InMemoryOrderRepository} - fake (stan sprawdzany po operacji; zależność zarządzana),</li>
 *   <li>{@link RecordingMailSender} - szpieg (wywołania sprawdzane po operacji; zależność niezarządzana),</li>
 *   <li>{@link ExpectingPaymentGateway} - mock (jedyny, bo liczba obciążeń należy do kontraktu),</li>
 *   <li>{@code null} w miejscu repozytorium, poczty i bramki, gdy ścieżka testu ich nie używa - atrapa (dummy).</li>
 * </ul>
 * Pusta lambda poczty w {@link #taxRateFromDeliveryCountry()} atrapą NIE jest: serwis ją wywołuje, tylko test
 * nie sprawdza skutku (atrapa ze slajdu „nie jest używana”).
 *
 * <p>Testy nie wiedzą, ile razy serwis pyta o stawkę ani czy czyta repozytorium - dlatego przechodzą na każdym
 * kroku refaktoryzacji.
 */
abstract class CheckoutContractTest {
    static final Cart CART = new Cart("PL", List.of(
            new CartLine("A-100", 2, new BigDecimal("45.00")),
            new CartLine("D-400", 2, new BigDecimal("5.00"))));
    static final TaxRates RATES = country -> switch (country) {
        case "PL" -> new BigDecimal("0.23");
        case "DE" -> new BigDecimal("0.19");
        default -> throw new IllegalArgumentException("no rate for " + country);
    };

    /** Sposób utworzenia serwisu - konstruktor wariantu albo serwisu z pakietu testowego. */
    interface CheckoutFactory {
        Checkout create(TaxRates rates, OrderRepository orders, MailSender mails, PaymentGateway payments);
    }

    /** Hook wariantu: serwis danego kroku. */
    protected abstract Checkout newCheckout(TaxRates rates, OrderRepository orders, MailSender mails,
            PaymentGateway payments);

    @Test
    @DisplayName("przykład ze slajdu: 100.00 netto, VAT 23% -> zamówienie 123.00, mail do klienta, jedno obciążenie")
    void slideExample() {
        slideExample(this::newCheckout);
    }

    static void slideExample(CheckoutFactory factory) {
        TaxRates rates = country -> new BigDecimal("0.23");             // stub: dostarcza dane
        var orders = new InMemoryOrderRepository();                    // fake: przechowuje stan
        var mails = new RecordingMailSender();                         // szpieg: zapamiętuje wiadomości
        var payments = new ExpectingPaymentGateway("4111", "123.00");  // mock: oczekuje jednego obciążenia
        var service = factory.create(rates, orders, mails, payments);

        OrderId id = service.checkout(CART, "4111", "jan@example.com");

        assertEquals(new BigDecimal("123.00"), orders.find(id).total());
        assertEquals(List.of("jan@example.com"), mails.recipients());
        payments.verify();
    }

    @Test
    @DisplayName("treść maila zawiera zapisaną kwotę")
    void mailBodyCarriesTotal() {
        var mails = new RecordingMailSender();
        newCheckout(RATES, new InMemoryOrderRepository(), mails, new ExpectingPaymentGateway("4111", "123.00"))
                .checkout(CART, "4111", "jan@example.com");
        assertEquals(List.of("Dziekujemy! Pobralismy 123.00 zl."), mails.bodies());
    }

    /** Weryfikacja zachowania tam, gdzie kolejność należy do kontraktu: mail dopiero po zapisie zamówienia. */
    @Test
    @DisplayName("kolejność: obciążenie, zapis, dopiero potem mail")
    void chargeThenSaveThenMail() {
        var log = new EventLog();
        PaymentGateway payments = (card, amount) -> log.record("charge " + card + " " + amount);
        newCheckout(RATES, new InMemoryOrderRepository(log), new RecordingMailSender(log), payments)
                .checkout(CART, "4111", "jan@example.com");
        assertEquals(List.of("charge 4111 123.00", "save ZAM-1", "mail jan@example.com"), log.events());
    }

    @Test
    @DisplayName("odmowa płatności: wyjątek, brak zapisu i brak maila")
    void declinedPaymentSavesAndSendsNothing() {
        var orders = new InMemoryOrderRepository();
        var mails = new RecordingMailSender();
        PaymentGateway declining = (card, amount) -> {
            throw new PaymentDeclinedException("card declined");
        };
        Checkout service = newCheckout(RATES, orders, mails, declining);
        assertThrows(PaymentDeclinedException.class, () -> service.checkout(CART, "4111", "jan@example.com"));
        assertEquals(0, orders.size());
        assertEquals(List.of(), mails.recipients());
    }

    @Test
    @DisplayName("stawka według kraju dostawy: DE 19% -> 119.00 (poczta: pusta implementacja, bez sprawdzania)")
    void taxRateFromDeliveryCountry() {
        var orders = new InMemoryOrderRepository();
        MailSender ignoredMails = (to, subject, body) -> { };      // wywoływana, ale test jej nie sprawdza
        Cart german = new Cart("DE", CART.lines());
        OrderId id = newCheckout(RATES, orders, ignoredMails, new ExpectingPaymentGateway("4111", "119.00"))
                .checkout(german, "4111", "jan@example.com");
        assertEquals(new BigDecimal("119.00"), orders.find(id).total());
    }

    /**
     * Atrapy (dummy): repozytorium, poczta i bramka są wymagane przez konstruktor, ale ta ścieżka ich nie używa -
     * serwis kończy się na stawce podatku. Wystarcza {@code null}. Gdyby serwis jednak sięgnął po którąś
     * z atrap, test padłby na {@code NullPointerException} zamiast oczekiwanego wyjątku.
     */
    @Test
    @DisplayName("kraj bez stawki: wyjątek ze stawek, zanim serwis dotknie repozytorium, poczty i bramki (atrapy)")
    void unknownCountryFailsBeforeAnyEffect() {
        Checkout service = newCheckout(RATES, null, null, null);
        Cart american = new Cart("US", CART.lines());
        var error = assertThrows(IllegalArgumentException.class,
                () -> service.checkout(american, "4111", "jan@example.com"));
        assertEquals("no rate for US", error.getMessage());
    }

    /**
     * Łapie zaokrąglanie brutto każdej pozycji osobno przy wyodrębnianiu {@code OrderPricing}:
     * 3 pozycje po 40.9959 -> 3 x 41.00 = 123.00 zamiast 122.99.
     */
    @Test
    @DisplayName("zaokrąglenie raz, na końcu: trzy pozycje po 33.33 netto -> 122.99")
    void roundedOnceAtTheEnd() {
        var orders = new InMemoryOrderRepository();
        CartLine line = new CartLine("C-300", 1, new BigDecimal("33.33"));
        Cart cart = new Cart("PL", List.of(line, line, line));
        OrderId id = newCheckout(RATES, orders, (to, subject, body) -> { }, new ExpectingPaymentGateway("4111", "122.99"))
                .checkout(cart, "4111", "jan@example.com");
        assertEquals(new BigDecimal("122.99"), orders.find(id).total());
    }
}
