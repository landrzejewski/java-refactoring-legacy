package pl.training.workshop.m5.s00b_dispatch_overloading;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Opłaty za płatności w partii rozliczeniowej. Wspólne dla start i wszystkich kroków.
 *
 * <p>Testy rozmawiają z płatnościami przez typ bazowy ({@link PaymentInfo}) i przez klienta
 * ({@link SettlementOperations}), który sam trzyma płatności w zmiennych typu {@code Payment}. Dlatego widzą błąd
 * wyboru przeciążenia: test wołający {@code fee(...)} na zmiennej typu {@code CardPayment} przeszedłby zawsze.
 */
abstract class DispatchContractTest {
    /** Hook wariantu: {@code new BatchSettlement()}. */
    protected abstract SettlementOperations newSettlement();

    /**
     * Świadoma zmiana zachowania od kroku 1: {@code @Override} ujawnił literówkę {@code feeDescripton()} w BLIK,
     * a jej poprawienie zmienia opis opłaty BLIK. To już nie refaktoryzacja - osobny commit i osobny test.
     */
    protected boolean fixesBlikFeeDescription() {
        return false;
    }

    private String expectedBlikDescription() {
        return fixesBlikFeeDescription() ? "opłata BLIK" : "opłata za pobranie";
    }

    @Nested
    @DisplayName("opłata za jedną płatność wyszukaną po identyfikatorze (zmienna typu Payment)")
    class SingleFee {
        /**
         * Łapie naiwny ruch: usunięcie rzutowań w {@code feeOf} („i tak wszystko to Payment”) przed zastąpieniem
         * przeciążeń metodą nadpisywaną. Wywołanie {@code fee(payment)} na zmiennej typu {@code Payment} wybiera
         * {@code fee(Payment)} i karta dostaje opłatę za pobranie.
         */
        @Test
        @DisplayName("karta trzymana jako Payment dostaje prowizję 1,5%, nie opłatę za pobranie")
        void cardLookedUpAsPaymentGetsCardFee() {
            SettlementOperations settlement = newSettlement();
            settlement.addCard("K1", new BigDecimal("200.00"));
            assertEquals(new BigDecimal("3.00"), settlement.feeOf("K1"));
        }

        @Test
        @DisplayName("BLIK trzymany jako Payment dostaje stałą opłatę 0.50")
        void blikLookedUpAsPaymentGetsBlikFee() {
            SettlementOperations settlement = newSettlement();
            settlement.addBlik("B1", new BigDecimal("80.00"));
            assertEquals(new BigDecimal("0.50"), settlement.feeOf("B1"));
        }

        @Test
        @DisplayName("pobranie kosztuje 5.00")
        void cashOnDeliveryGetsStandardFee() {
            SettlementOperations settlement = newSettlement();
            settlement.addCashOnDelivery("P1", new BigDecimal("80.00"));
            assertEquals(new BigDecimal("5.00"), settlement.feeOf("P1"));
        }

        @Test
        @DisplayName("nieznany identyfikator: wyjątek z identyfikatorem")
        void unknownPaymentIsRejected() {
            var error = assertThrows(IllegalArgumentException.class, () -> newSettlement().feeOf("X9"));
            assertEquals("no payment X9", error.getMessage());
        }
    }

    @Nested
    @DisplayName("partia mieszana")
    class MixedBatch {
        /**
         * Łapie naiwny ruch: scalenie list w {@code List<Payment>} (krok 3) przed krokiem 2. Pętla po
         * {@code List<Payment>} woła wtedy {@code fee(Payment)} dla każdej płatności i suma wynosi 20.00 zamiast 9.00.
         * Kod kompiluje się bez ostrzeżeń.
         */
        @Test
        @DisplayName("suma opłat partii: dwie karty, BLIK i pobranie")
        void mixedBatchTotalFees() {
            SettlementOperations settlement = newSettlement();
            settlement.addCard("K1", new BigDecimal("200.00"));     // 3.00
            settlement.addBlik("B1", new BigDecimal("80.00"));      // 0.50
            settlement.addCashOnDelivery("P1", new BigDecimal("120.00")); // 5.00
            settlement.addCard("K2", new BigDecimal("33.33"));      // 0.49995 -> 0.50
            assertEquals(new BigDecimal("9.00"), settlement.totalFees());
        }

        @Test
        @DisplayName("pusta partia nie ma opłat")
        void emptyBatchHasNoFees() {
            assertEquals(BigDecimal.ZERO, newSettlement().totalFees());
        }
    }

    @Nested
    @DisplayName("opis opłaty (nadpisanie wybiera maszyna wirtualna)")
    class FeeDescription {
        @Test
        @DisplayName("karta: opis prowizji przez typ bazowy")
        void cardDescriptionThroughBaseType() {
            PaymentInfo card = newSettlement().addCard("K1", new BigDecimal("200.00"));
            assertEquals("prowizja kartowa 1,5%", card.feeDescription());
        }

        /**
         * W start {@code BlikPayment.feeDescripton()} (literówka) niczego nie nadpisuje, więc przez typ bazowy
         * wychodzi opis pobrania. Test przypina to zachowanie w start, a od kroku 1 oczekuje poprawionego opisu.
         */
        @Test
        @DisplayName("BLIK: opis przez typ bazowy (w start: błędny opis pobrania)")
        void blikDescriptionThroughBaseType() {
            PaymentInfo blik = newSettlement().addBlik("B1", new BigDecimal("80.00"));
            assertEquals(expectedBlikDescription(), blik.feeDescription());
        }

        @Test
        @DisplayName("linia potwierdzenia łączy opis i kwotę opłaty")
        void confirmationLines() {
            SettlementOperations settlement = newSettlement();
            settlement.addCard("K1", new BigDecimal("200.00"));
            settlement.addBlik("B1", new BigDecimal("80.00"));
            assertEquals("K1: prowizja kartowa 1,5% 3.00 zł", settlement.confirmationLine("K1"));
            assertEquals("B1: " + expectedBlikDescription() + " 0.50 zł", settlement.confirmationLine("B1"));
        }
    }
}
