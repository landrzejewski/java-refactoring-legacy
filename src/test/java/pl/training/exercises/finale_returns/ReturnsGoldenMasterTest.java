package pl.training.exercises.finale_returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static pl.training.exercises.finale_returns.ReturnsFixture.deliveredOrder;
import static pl.training.exercises.finale_returns.ReturnsFixture.line;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.finale_returns.start.orders.OrderService;
import pl.training.exercises.finale_returns.start.returns.RefundQuoteService;
import pl.training.exercises.finale_returns.start.returns.ReturnService;
import pl.training.support.Approvals;

/**
 * Zachowanie obszaru zwrotów zapisane PRZED refaktoryzacją (slajd 2.7, „Wynik wzorcowy”).
 *
 * <p>Wynik mówi, jak system działa, a nie jak powinien. Utrwala m.in.:
 * <ul>
 *   <li>wycenę w portalu różną o 1 grosz od faktycznego zwrotu (ZAM-2, MUG-1);</li>
 *   <li>kod {@code NOT_DELIVERED} dla zamówienia już w całości zwróconego;</li>
 *   <li>zwrot 0.00 zł z e-mailem, ale bez wywołania bramki;</li>
 *   <li>kolejność odmów: dla zamówienia po terminie i ze złą liczbą sztuk wynik to {@code TOO_LATE}.</li>
 * </ul>
 * Każda zmiana tych punktów to zmiana zachowania: decyzja właściciela reguły, osobny commit i świadome
 * zatwierdzenie nowego pliku {@code finale-returns.txt}.
 */
@DisplayName("ćwiczenie końcowe: golden master zwrotów")
final class ReturnsGoldenMasterTest {
    private final ReturnService returns = new ReturnService();
    private final RefundQuoteService quotes = new RefundQuoteService();
    private final OrderService orders = new OrderService();
    private final StringBuilder out = new StringBuilder();

    @BeforeEach
    void setUp() {
        ReturnsFixture.reset();
    }

    @AfterEach
    void tearDown() {
        ReturnsFixture.restoreClock();
    }

    @Test
    @DisplayName("dzień działu zwrotów daje wynik identyczny z zatwierdzonym")
    void dayOfReturnsMatchesApprovedOutput() {
        deliveredOrder("ZAM-1", "anna@shop.example", 10, line("TEL-1", 1, "1128.51"), line("CASE-1", 2, "49.90"));
        deliveredOrder("ZAM-2", "piotr@shop.example", 20, line("MUG-1", 3, "33.35"), line("BOOK-1", 1, "15.00"));
        deliveredOrder("ZAM-3", "ewa@shop.example", 14, line("SHOE-1", 1, "259.00"));
        deliveredOrder("ZAM-4", "jan@shop.example", 15, line("SHOE-2", 1, "259.00"));
        deliveredOrder("ZAM-5", "ola@shop.example", 30, line("HAT-1", 1, "80.00"));
        deliveredOrder("ZAM-6", "tomek@shop.example", 31, line("HAT-2", 1, "80.00"));
        orders.registerPaid("ZAM-7", "kasia@shop.example", "card-ZAM-7", List.of(line("BAG-1", 1, "120.00")));

        quoteAndReturn("ZAM-1", "TEL-1", 1, "uszkodzony");
        quoteAndReturn("ZAM-1", "CASE-1", 3, "nie pasuje");
        quoteAndReturn("ZAM-1", "CASE-1", 2, "nie pasuje");
        quoteAndReturn("ZAM-1", "CASE-1", 1, "jeszcze raz");
        quoteAndReturn("ZAM-2", "MUG-1", 0, "pomyłka");
        quoteAndReturn("ZAM-2", "XXX-9", 1, "nie ten towar");
        quoteAndReturn("ZAM-2", "MUG-1", 3, "obtłuczone");
        quoteAndReturn("ZAM-2", "BOOK-1", 1, "rozmyślił się");
        quoteAndReturn("ZAM-3", "SHOE-1", 1, "za małe");
        quoteAndReturn("ZAM-4", "SHOE-2", 1, "za duże");
        quoteAndReturn("ZAM-5", "HAT-1", 1, "kolor");
        quoteAndReturn("ZAM-6", "HAT-2", 5, "kolor");
        quoteAndReturn("ZAM-7", "BAG-1", 1, "niepotrzebna");
        quoteAndReturn("ZAM-99", "TEL-1", 1, "nie wiem");

        out.append("== statusy zamówień\n");
        for (String id : List.of("ZAM-1", "ZAM-2", "ZAM-3", "ZAM-4", "ZAM-5", "ZAM-6", "ZAM-7", "ZAM-99")) {
            out.append(id).append(' ').append(orders.statusOf(id)).append('\n');
        }
        section("bramka zwrotów", ReturnsFixture.refunds());
        section("poczta", ReturnsFixture.emails());
        section("dziennik", ReturnsFixture.audit());

        Approvals.verify("finale-returns.txt", out.toString());
    }

    /**
     * Charakteryzacja obecnej awarii (slajd 9.8, „sprzężenie czasowe”): serwer poczty odrzuca adres PO
     * wypłacie pieniędzy, więc wyjątek przerywa zwrot, którego nikt nie zapisał. Ponowienie żądania wypłaca
     * pieniądze drugi raz.
     *
     * <p>To błąd, ale dziś tak działa system. Gdy wprowadzisz zdarzenia i skrzynkę nadawczą, ten test
     * MUSI się zmienić: to zmiana zachowania - osobny commit, nowy test opisujący nowe zachowanie i zgoda
     * właściciela obszaru zwrotów.
     */
    @Test
    @DisplayName("obecnie: odrzucony e-mail przerywa zwrot po wypłacie, ponowienie wypłaca drugi raz")
    void notificationFailureRefundsWithoutRecordingReturn() {
        deliveredOrder("ZAM-8", "marek@bounce.example", 5, line("LAMP-1", 2, "50.00"));

        assertThrows(IllegalStateException.class, () -> returns.requestReturn("ZAM-8", "LAMP-1", 1, "nie świeci"));
        assertThrows(IllegalStateException.class, () -> returns.requestReturn("ZAM-8", "LAMP-1", 1, "nie świeci"));

        assertEquals(List.of("REFUND card-ZAM-8 50.00", "REFUND card-ZAM-8 50.00"), ReturnsFixture.refunds());
        assertEquals("DELIVERED", orders.statusOf("ZAM-8"));
        assertEquals(List.of(), ReturnsFixture.audit(), "dziennik na końcu metody nie został zapisany");
    }

    private void quoteAndReturn(String orderId, String sku, int quantity, String reason) {
        out.append("quote  ").append(orderId).append(' ').append(sku).append(" x").append(quantity)
                .append(" = ").append(quotes.quote(orderId, sku, quantity).toPlainString()).append('\n');
        out.append("return ").append(orderId).append(' ').append(sku).append(" x").append(quantity)
                .append(" (").append(reason).append(") = ")
                .append(returns.requestReturn(orderId, sku, quantity, reason)).append('\n');
    }

    private void section(String title, List<String> lines) {
        out.append("== ").append(title).append('\n');
        lines.forEach(line -> out.append(line).append('\n'));
    }
}
