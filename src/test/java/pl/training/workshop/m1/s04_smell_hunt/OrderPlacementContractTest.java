package pl.training.workshop.m1.s04_smell_hunt;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test charakteryzujący metody ze slajdu 1.4. Zapach to hipoteza (slajd „Badanie zapachu przed decyzją
 * o zmianie”), a ten test jest „najmniejszym krokiem, który dostarcza brakującej informacji”: utrwala,
 * co metoda robi, zanim ktokolwiek zacznie usuwać zapachy.
 */
abstract class OrderPlacementContractTest {
    private static final double EPSILON = 1e-9;

    protected abstract OrderPlacement service();

    @BeforeEach
    void seedDatabase() {
        Db.reset();
        Mailer.reset();
        Db.CUSTOMERS.put("K1", new Object[] {"K1", "anna@example.com", "Anna", "VIP"});
        Db.CUSTOMERS.put("K2", new Object[] {"K2", "jan@example.com", "Jan", "STANDARD"});
        Db.PRICES.put("KUBEK", 25.0);
        Db.PRICES.put("EKSPRES", 485.0);
        Db.PRICES.put("LAMPA", 250.0);
    }

    @AfterEach
    void cleanUp() {
        Db.reset();
        Mailer.reset();
    }

    private Object[] place(String customer, String sku, int qty, boolean express, boolean gift) {
        assertEquals("OK", service().placeOrder(customer, new String[] {sku}, new int[] {qty}, express, gift));
        return onlyOrder();
    }

    private static Object[] onlyOrder() {
        assertEquals(1, Db.ORDERS.size(), "dokładnie jeden zapis");
        return Db.ORDERS.values().iterator().next();
    }

    private static double total(Object[] order) {
        return (double) order[3];
    }

    @Test
    @DisplayName("zwykłe zamówienie: OK, jeden zapis {klient, skus, qty, suma, prezent}")
    void savesOneOrderRecord() {
        Object[] order = place("K2", "KUBEK", 2, false, false);
        assertEquals("K2", order[0]);
        assertArrayEquals(new String[] {"KUBEK"}, (String[]) order[1]);
        assertArrayEquals(new int[] {2}, (int[]) order[2]);
        assertEquals(50.0, total(order), EPSILON);
        assertEquals(false, order[4]);
    }

    /**
     * Pułapka kolejności: 485 + 19.9 = 504.9 przekracza próg, więc VIP dostaje 10%. Łapie wycenę, która
     * nalicza rabat VIP od samych towarów, a opłatę express dopiero potem (wynik 504.9).
     */
    @Test
    @DisplayName("VIP: opłata express jest doliczana PRZED progiem 500 - 485 + 19.9 daje rabat 10%")
    void vipThresholdIncludesExpressFee() {
        assertEquals(454.41, total(place("K1", "EKSPRES", 1, true, false)), EPSILON);
    }

    @Test
    @DisplayName("VIP bez express: 485 to za mało na rabat")
    void vipBelowThresholdWithoutExpress() {
        assertEquals(485.0, total(place("K1", "EKSPRES", 1, false, false)), EPSILON);
    }

    /** Łapie {@code >=} zamiast {@code >} przy nazywaniu progu. */
    @Test
    @DisplayName("VIP z dokładnie 500.00: bez rabatu (próg jest ostry)")
    void vipExactlyAtThresholdHasNoDiscount() {
        assertEquals(500.0, total(place("K1", "LAMPA", 2, false, false)), EPSILON);
    }

    @Test
    @DisplayName("klient zwykły powyżej 500: bez rabatu")
    void standardCustomerAboveThresholdHasNoDiscount() {
        assertEquals(750.0, total(place("K2", "LAMPA", 3, false, false)), EPSILON);
    }

    /** customer[1] to e-mail, customer[2] to imię - indeksy łatwo pomylić przy wprowadzaniu obiektu klienta. */
    @Test
    @DisplayName("mail trafia na adres z customer[1]")
    void mailGoesToCustomerEmail() {
        place("K1", "KUBEK", 1, false, false);
        assertEquals(List.of("anna@example.com: Zamówienie przyjęte"), Mailer.OUTBOX);
    }

    @Test
    @DisplayName("prezent jest zapisany jako flaga w rekordzie")
    void giftFlagIsStored() {
        assertEquals(true, place("K2", "KUBEK", 1, false, true)[4]);
    }

    /**
     * Suma zostaje typu {@code double} i ma błąd reprezentacji (504.9 * 0.9 = 454.40999...). Porównanie
     * z deltą jest świadome. Zmiana na BigDecimal zmieniłaby zapisany rekord - to nie refaktoryzacja.
     */
    @Test
    @DisplayName("suma w rekordzie zostaje typu double (zmiana na BigDecimal to zmiana zachowania)")
    void totalStaysDouble() {
        Object[] order = place("K1", "EKSPRES", 1, true, false);
        assertInstanceOf(Double.class, order[3]);
        assertEquals(454.41, total(order), EPSILON);
    }

    /** Rekord to format trwały: zamiana tablic na {@code List<OrderLine>} zepsułaby odczyt starych danych. */
    @Test
    @DisplayName("pozycje w rekordzie zostają tablicami String[] i int[]")
    void linesStoredAsArrays() {
        Object[] order = place("K2", "KUBEK", 3, false, false);
        assertInstanceOf(String[].class, order[1]);
        assertInstanceOf(int[].class, order[2]);
    }

    /**
     * Nieznany klient przy kwocie do 500: zamówienie zostaje zapisane, a potem leci NPE przy wysyłce maila.
     * Łapie „porządkowanie”, które odczytuje pola klienta na początku metody (NPE przed zapisem).
     */
    @Test
    @DisplayName("nieznany klient: zamówienie zapisane, potem NullPointerException, mail nie wychodzi")
    void unknownCustomerIsSavedThenFails() {
        assertThrows(NullPointerException.class,
                () -> service().placeOrder("K9", new String[] {"KUBEK"}, new int[] {1}, false, false));
        assertEquals(1, Db.ORDERS.size());
        assertEquals(List.of(), Mailer.OUTBOX);
    }
}
