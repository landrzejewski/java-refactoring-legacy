package pl.training.workshop.m4.s06_extract_class;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Publiczne API zamówienia i powiadomienia zapisane przed wyodrębnieniem klasy (slajdy 4.6). Testy używają
 * wyłącznie API {@code Order} sprzed zmiany: wyodrębnienie ma być dla klientów niewidoczne.
 */
abstract class OrderContactContractTest {
    private final EventLog log = new EventLog();
    private final Messaging messaging = new Messaging() {
        @Override
        public void sms(String phone, String text) {
            log.record("sms " + phone + ": " + text);
        }

        @Override
        public void email(String address, String text) {
            log.record("email " + address + ": " + text);
        }
    };

    protected abstract OrderContact newOrder(String id, BigDecimal total, String name, String email, String phone,
            boolean marketingConsent);

    /** Hook wariantu: {@code new OrderNotifier(messaging).orderShipped(order)}. */
    protected abstract void notifyShipped(OrderContact order, Messaging messaging);

    private OrderContact anna(String phone, boolean consent) {
        return newOrder("ZAM-12", new BigDecimal("349.00"), "Anna Nowak", "anna.nowak@example.com", phone, consent);
    }

    @Test
    @DisplayName("gettery zamówienia zwracają dane kontaktowe bez zmian")
    void gettersStillWork() {
        OrderContact order = anna("600100200", true);
        assertEquals("Anna Nowak", order.customerName());
        assertEquals("anna.nowak@example.com", order.customerEmail());
        assertEquals("600100200", order.customerPhone());
        assertEquals(true, order.marketingConsent());
    }

    @Test
    @DisplayName("maskowanie e-maila: pierwsza litera, trzy gwiazdki, domena")
    void masksEmail() {
        assertEquals("a***@example.com", anna(null, false).maskedEmail());
    }

    @Test
    @DisplayName("klient z telefonem dostaje SMS o wysyłce")
    void customerWithPhoneGetsSms() {
        notifyShipped(anna("600100200", false), messaging);
        assertEquals(List.of("sms 600100200: Zamówienie ZAM-12 zostało wysłane"), log.events());
    }

    /** Łapie uproszczenie reguły przy przenoszeniu do {@code canReceiveSms} (np. tylko {@code phone != null}). */
    @Test
    @DisplayName("telefon z samych spacji: powiadomienie idzie e-mailem")
    void blankPhoneFallsBackToEmail() {
        notifyShipped(anna("  ", false), messaging);
        assertEquals(List.of("email anna.nowak@example.com: Zamówienie ZAM-12 zostało wysłane"), log.events());
    }

    @Test
    @DisplayName("brak telefonu: powiadomienie e-mailem, a zgoda marketingowa dokłada drugi e-mail")
    void noPhoneAndMarketingConsent() {
        notifyShipped(anna(null, true), messaging);
        assertEquals(List.of(
                "email anna.nowak@example.com: Zamówienie ZAM-12 zostało wysłane",
                "email anna.nowak@example.com: Anna Nowak, mamy dla Ciebie kod -10% na kolejne zakupy"), log.events());
    }

    @Test
    @DisplayName("zmiana e-maila jest widoczna w getterze, masce i powiadomieniu")
    void changedEmailIsUsedEverywhere() {
        OrderContact order = anna(null, false);
        order.changeEmail("a.nowak@poczta.example");
        assertEquals("a.nowak@poczta.example", order.customerEmail());
        assertEquals("a***@poczta.example", order.maskedEmail());
        notifyShipped(order, messaging);
        assertEquals(1, log.count("email a.nowak@poczta.example"));
    }

    @Test
    @DisplayName("pusty e-mail jest odrzucony przez zamówienie i niczego nie zmienia")
    void blankEmailIsRejected() {
        OrderContact order = anna(null, false);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> order.changeEmail(" "));
        assertEquals("pusty adres e-mail w zamówieniu ZAM-12", error.getMessage());
        assertEquals("anna.nowak@example.com", order.customerEmail());
    }
}
