package pl.training.workshop.m1.s01_legacy_definition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Testy charakteryzujące sum zamówienia (slajd 1.1: kod bez testów to kod legacy w sensie Feathersa).
 *
 * <p>Testy opisują to, co kod ROBI, a nie to, co powinien robić. Dlatego przechodzą na start: to warunek,
 * żeby były testami charakteryzującymi. Grupa „krok 1” powstaje w kroku 1, grupa „krok 2” w kroku 2.
 * Ten sam zestaw przechodzi na każdym wariancie, bo żaden krok sceny nie zmienia zachowania.
 */
abstract class OrderTotalsContractTest {
    private static final List<CartLine> SMALL_CART = List.of(
            new CartLine("KUBEK", new BigDecimal("24.99"), 2),
            new CartLine("CZAJNIK", new BigDecimal("129.00"), 1)); // towary: 178.98

    /** Hook wariantu: sumy zamówienia. */
    protected abstract TotalsCalculation totals();

    /** Hook wariantu: mail potwierdzający. */
    protected abstract ConfirmationText mail();

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(expected, actual.toPlainString());
    }

    @Nested
    @DisplayName("krok 1: testy charakteryzujące")
    class Characterization {
        @Test
        @DisplayName("małe zamówienie: dostawa 14.99, VAT 23%, bez rabatu")
        void smallOrderPaysShipping() {
            Totals totals = totals().calculate(SMALL_CART, 3);
            assertAmount("178.98", totals.goods());
            assertAmount("0.00", totals.loyaltyDiscount());
            assertAmount("14.99", totals.shipping());
            assertAmount("41.17", totals.vat());
            assertAmount("235.14", totals.gross());
        }

        @Test
        @DisplayName("stały klient (10 zamówień) dostaje 5% rabatu od towarów")
        void loyalCustomerGetsFivePercent() {
            Totals totals = totals().calculate(SMALL_CART, 10);
            assertAmount("8.95", totals.loyaltyDiscount());
            assertAmount("39.11", totals.vat());
            assertAmount("224.13", totals.gross());
        }

        @Test
        @DisplayName("dostawa jest darmowa od 200.00 zł włącznie, 199.99 zł jeszcze płaci")
        void freeShippingFrom200Inclusive() {
            Totals exactly200 = totals().calculate(List.of(new CartLine("LAMPA", new BigDecimal("100.00"), 2)), 0);
            Totals below = totals().calculate(List.of(new CartLine("LAMPA", new BigDecimal("199.99"), 1)), 0);
            assertAmount("0.00", exactly200.shipping());
            assertAmount("246.00", exactly200.gross());
            assertAmount("14.99", below.shipping());
        }

        /** Zachowanie, którego nie opisuje regulamin - znane tylko z kodu (ryzyko funkcjonalne, slajd 1.2). */
        @Test
        @DisplayName("próg darmowej dostawy jest sprawdzany PO rabacie stałego klienta")
        void shippingThresholdAfterLoyaltyDiscount() {
            Totals totals = totals().calculate(List.of(new CartLine("LAMPA", new BigDecimal("210.00"), 1)), 10);
            assertAmount("10.50", totals.loyaltyDiscount());
            assertAmount("14.99", totals.shipping());
        }

        @Test
        @DisplayName("mail stałego klienta podaje kwotę rabatu")
        void mailShowsLoyaltyDiscount() {
            assertEquals("""
                    Dziękujemy, Anna!
                    Wartość towarów: 178.98 zł
                    Rabat stałego klienta (5%): -8.95 zł
                    """, mail().body("Anna", SMALL_CART, 10));
        }

        /**
         * Reguła stałego klienta ma dwie kopie: {@code paidOrders >= 10} w sumach i {@code paidOrders > 9}
         * w mailu. Test pilnuje, że na granicy obie kopie mówią to samo. Łapie zmianę jednej kopii bez drugiej
         * (np. próg 10 -&gt; 11 tylko w OrderTotals).
         */
        @Test
        @DisplayName("obie kopie reguły stałego klienta są zgodne na granicy 9/10 zamówień")
        void loyaltyCopiesAgreeAtBoundary() {
            assertAmount("0.00", totals().calculate(SMALL_CART, 9).loyaltyDiscount());
            assertFalse(mail().body("Anna", SMALL_CART, 9).contains("Rabat"));

            BigDecimal discount = totals().calculate(SMALL_CART, 10).loyaltyDiscount();
            assertTrue(mail().body("Anna", SMALL_CART, 10).contains("-" + discount + " zł"));
        }
    }

    @Nested
    @DisplayName("krok 2: defekt utrwalony, nie naprawiony")
    class PinnedDefect {
        /**
         * Regulamin §4: VAT od towarów po rabatach ORAZ od dostawy. Kod liczy VAT tylko od towarów.
         * Test utrwala obecny (błędny) wynik. Naprawa „przy okazji” zmieniłaby kwoty na rachunkach,
         * więc wymaga decyzji właściciela reguły, osobnego testu i osobnego commita - wtedy ten test
         * zostanie świadomie zmieniony.
         */
        @Test
        @DisplayName("DEFEKT: VAT nie obejmuje dostawy (wg regulaminu 44.61) - utrwalony, nie naprawiony")
        void defect_shippingNotTaxed() {
            Totals totals = totals().calculate(SMALL_CART, 3);
            BigDecimal byRegulation = totals.goods().add(totals.shipping())
                    .multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
            assertAmount("44.61", byRegulation);
            assertNotEquals(byRegulation, totals.vat());
            assertAmount("41.17", totals.vat());
        }
    }
}
