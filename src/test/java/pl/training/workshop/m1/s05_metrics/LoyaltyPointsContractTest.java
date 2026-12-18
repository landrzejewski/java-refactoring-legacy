package pl.training.workshop.m1.s05_metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Ścieżki bazowe metody {@code loyaltyPoints} (slajd 1.5, „Złożoność cyklomatyczna”): V(G) = 6, więc sześć
 * testów - po jednym na ścieżkę liniowo niezależną. Każda kolejna ścieżka różni się jedną decyzją od ścieżki
 * wcześniejszej: 2, 3 i 4 od ścieżki 1, 5 od 4, a 6 od 5.
 *
 * <p>Ten sam zestaw przechodzi na każdym kroku: klauzula strażnicza i wyodrębnienia zmieniają złożoność
 * poznawczą, ale nie liczbę zachowań do sprawdzenia przez metodę publiczną.
 */
abstract class LoyaltyPointsContractTest {
    /** Liczba decyzji metody ze slajdu powiększona o 1. Pilnuje jej {@code BasisPathCountTest}. */
    static final int CYCLOMATIC_COMPLEXITY = 6;

    private static final BigDecimal NOT_ABOVE_100 = new BigDecimal("100.00");

    protected abstract LoyaltyRule rule();

    private int points(BigDecimal total, boolean online, OrderLine... lines) {
        return rule().loyaltyPoints(new Order(total, online, List.of(lines)));
    }

    @Nested
    @DisplayName("ścieżki bazowe (V(G) = 6)")
    class BasisPaths {
        /**
         * Ścieżka 1 sprawdza też granicę: 100.00 to jeszcze nie „ponad 100” - zabija mutację {@code >} na {@code >=}.
         * Tę samą kwotę mają ścieżki 3-6, więc one także zabijają tę mutację.
         */
        @Test
        @DisplayName("ścieżka 1: wszystkie decyzje fałszywe, pętla pusta (kwota dokładnie 100.00) -> 0")
        void path1_allFalseEmptyLoop() {
            assertEquals(0, points(NOT_ABOVE_100, false));
        }

        @Test
        @DisplayName("ścieżka 2: decyzja 1 prawdziwa (kwota 100.01) -> 1")
        void path2_totalAbove100() {
            assertEquals(1, points(new BigDecimal("100.01"), false));
        }

        @Test
        @DisplayName("ścieżka 3: decyzja 2 prawdziwa (online) -> 1")
        void path3_online() {
            assertEquals(1, points(NOT_ABOVE_100, true));
        }

        /** Łapie złe odwrócenie warunku w klauzuli strażniczej ({@code !promoted && free}). */
        @Test
        @DisplayName("ścieżka 4: pętla wykonana, pozycja bez promocji -> 0")
        void path4_lineNotPromoted() {
            assertEquals(0, points(NOT_ABOVE_100, false, new OrderLine("KUBEK", false, false)));
        }

        @Test
        @DisplayName("ścieżka 5: pozycja w promocji, ale gratis -> 0")
        void path5_promotedButFree() {
            assertEquals(0, points(NOT_ABOVE_100, false, new OrderLine("KUBEK", true, true)));
        }

        @Test
        @DisplayName("ścieżka 6: pozycja w promocji i płatna -> 1")
        void path6_promotedAndPaid() {
            assertEquals(1, points(NOT_ABOVE_100, false, new OrderLine("KUBEK", true, false)));
        }
    }
}
