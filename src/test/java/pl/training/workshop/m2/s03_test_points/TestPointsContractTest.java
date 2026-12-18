package pl.training.workshop.m2.s03_test_points;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Testy zachowania przez publiczne miejsce testowania {@code confirm(order)}: kwota w {@link Confirmation}
 * i wysłany mail. Nie znają metod prywatnych ani liczby wywołań {@link VatRates}, więc przechodzą na każdym
 * kroku refaktoryzacji (odporność na refaktoryzację, Khorikov).
 *
 * <p>Tabela {@link #CASES} jest wspólna z {@code SensitivityTest}, który sprawdza jej czułość na mutancie.
 */
abstract class TestPointsContractTest {
    static final Map<String, BigDecimal> RATES = Map.of(
            "ELECTRONICS", new BigDecimal("0.23"),
            "BOOKS", new BigDecimal("0.05"),
            "GIFT_CARD", new BigDecimal("0.00"));

    static final VatRates VAT = category -> {
        BigDecimal rate = RATES.get(category);
        if (rate == null) {
            throw new IllegalArgumentException("No VAT rate for " + category);
        }
        return rate;
    };

    record TotalCase(String name, CustomerOrder order, BigDecimal expected) {
    }

    static final TotalCase SMALL = new TotalCase("2 x 45.00 elektronika: 110.70 + dostawa 14.99",
            order(item("ELECTRONICS", 2, "45.00")), new BigDecimal("125.69"));
    static final TotalCase MIXED = new TotalCase("elektronika 100.00 + książka 100.00: 228.00, dostawa darmowa",
            order(item("ELECTRONICS", 1, "100.00"), item("BOOKS", 1, "100.00")), new BigDecimal("228.00"));
    static final TotalCase EXACTLY_200 = new TotalCase("dokładnie 200.00 brutto: dostawa PŁATNA (próg ostry)",
            order(item("ELECTRONICS", 1, "162.60")), new BigDecimal("214.99"));
    static final TotalCase JUST_ABOVE_200 = new TotalCase("200.01 brutto: dostawa darmowa",
            order(item("ELECTRONICS", 1, "162.61")), new BigDecimal("200.01"));
    static final TotalCase ZERO_RATE = new TotalCase("karta podarunkowa (VAT 0): netto + dostawa",
            order(item("GIFT_CARD", 1, "50.00")), new BigDecimal("64.99"));

    static final List<TotalCase> CASES = List.of(SMALL, MIXED, EXACTLY_200, JUST_ABOVE_200, ZERO_RATE);

    static OrderItem item(String category, int quantity, String unitNet) {
        return new OrderItem("SKU-" + category, category, quantity, new BigDecimal(unitNet));
    }

    static CustomerOrder order(OrderItem... items) {
        return new CustomerOrder("ZAM-1", "jan@example.com", List.of(items));
    }

    private final EventLog mails = new EventLog();
    private final Mailer mailer = (to, subject, body) -> mails.record(to + " | " + subject + " | " + body);

    /** Hook wariantu: serwis potwierdzeń danego kroku. */
    protected abstract OrderConfirmations newService(VatRates rates, Mailer mailer);

    private void assertTotal(TotalCase c) {
        assertEquals(c.expected(), newService(VAT, mailer).confirm(c.order()).total(), c.name());
    }

    @Test
    @DisplayName("2 x 45.00 elektronika: 125.69 z dostawą")
    void smallOrderPaysShipping() {
        assertTotal(SMALL);
    }

    @Test
    @DisplayName("stawki VAT według kategorii, powyżej 200 bez dostawy: 228.00")
    void mixedCategories() {
        assertTotal(MIXED);
    }

    /** Ten przypadek zabija mutanta {@code >} -> {@code >=} (SensitivityTest). Bez niego granica jest niechroniona. */
    @Test
    @DisplayName("granica: dokładnie 200.00 brutto - dostawa płatna (214.99)")
    void exactly200PaysShipping() {
        assertTotal(EXACTLY_200);
    }

    @Test
    @DisplayName("granica: 200.01 brutto - dostawa darmowa")
    void justAbove200IsFree() {
        assertTotal(JUST_ABOVE_200);
    }

    @Test
    @DisplayName("stawka 0: kwota netto bez zaokrąglania + dostawa (64.99)")
    void zeroRate() {
        assertTotal(ZERO_RATE);
    }

    @Test
    @DisplayName("mail do klienta z kwotą - ta sama treść co w Confirmation")
    void mailCarriesTotal() {
        Confirmation confirmation = newService(VAT, mailer).confirm(SMALL.order());
        String body = "Zamowienie ZAM-1 przyjete. Do zaplaty: 125.69 zl";
        assertEquals(body, confirmation.mailBody());
        assertEquals(List.of("jan@example.com | Potwierdzenie ZAM-1 | " + body), mails.events());
    }

    @Test
    @DisplayName("nieznana kategoria: wyjątek stawek przechodzi dalej, mail nie wychodzi")
    void unknownCategoryFailsBeforeMail() {
        OrderConfirmations service = newService(VAT, mailer);
        assertThrows(IllegalArgumentException.class, () -> service.confirm(order(item("FOOD", 1, "10.00"))));
        assertEquals(List.of(), mails.events());
    }
}
