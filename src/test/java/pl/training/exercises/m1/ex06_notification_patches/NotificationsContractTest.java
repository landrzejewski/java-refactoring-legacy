package pl.training.exercises.m1.ex06_notification_patches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Testy charakteryzujące łatek powiadomień - wspólne dla start i solution. */
abstract class NotificationsContractTest {
    /** Status o długości dobranej tak, że cały SMS ma dokładnie 160 znaków. */
    private static final String STATUS_FOR_160 = "x".repeat(160 - "Zamówienie Z1: ".length() - " -ShopLegacy".length());

    protected abstract Notifications composer();

    @Test
    @DisplayName("SMS: „Zamówienie Z1: wysłane -ShopLegacy”")
    void plainSms() {
        assertEquals("Zamówienie Z1: wysłane -ShopLegacy", composer().sms("Z1", "wysłane", false));
    }

    @Test
    @DisplayName("flaga english: tekst po angielsku")
    void englishFlag() {
        assertEquals("Order Z1: shipped -ShopLegacy", composer().sms("Z1", "shipped", true));
    }

    @Test
    @DisplayName("przedsprzedaż (PRE...): stały tekst zamiast statusu")
    void preorderSms() {
        assertEquals("Przedsprzedaż PRE-9: wyślemy w dniu premiery -ShopLegacy", composer().sms("PRE-9", "wysłane", false));
    }

    /** Rozjazd łatek: reguła przedsprzedaży trafiła tylko do SMS-a. Utrwalony, nie naprawiony. */
    @Test
    @DisplayName("ROZJAZD: push nie zna przedsprzedaży - utrwalony")
    void pushIgnoresPreorder() {
        assertEquals("Zamówienie PRE-9: wysłane -ShopLegacy", composer().push("PRE-9", "wysłane", false));
    }

    /** Łapie {@code >=} zamiast {@code >} przy scalaniu kopii (jedna jest zapisana jako >= 161). */
    @Test
    @DisplayName("dokładnie 160 znaków: bez skracania")
    void exactly160IsNotTruncated() {
        String sms = composer().sms("Z1", STATUS_FOR_160, false);
        assertEquals(160, sms.length());
        assertTrue(sms.endsWith(" -ShopLegacy"));
        assertEquals(sms, composer().push("Z1", STATUS_FOR_160, false));
    }

    /** Łapie scalenie, które skraca przed doklejeniem podpisu (wynik dłuższy niż 160). */
    @Test
    @DisplayName("161 znaków: skrócone do 160 z „...” - podpis doklejany PRZED skróceniem, więc ucięty")
    void longMessageTruncatedAfterSigning() {
        String sms = composer().sms("Z1", STATUS_FOR_160 + "y", false);
        assertEquals(160, sms.length());
        assertTrue(sms.endsWith(" -ShopLe..."));
        assertEquals(sms, composer().push("Z1", STATUS_FOR_160 + "y", false));
    }
}
