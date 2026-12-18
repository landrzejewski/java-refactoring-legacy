package pl.training.workshop.m6.s02_polymorphism;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Reguły członkostwa: każda reguła dla każdego rodzaju, przypadek brzegowy i nieznany kod z bazy.
 * Spisane przed refaktoryzacją; każdy wariant sceny dziedziczy te same testy.
 *
 * <pre>
 * | rodzaj   | opłata miesięczna    | próg darmowej dostawy | mnożnik punktów |
 * | BASIC    | 0.00                 | 200.00                | 1               |
 * | PLUS     | 19.99                | 0.00                  | 2               |
 * | BUSINESS | 12.00 × użytkownicy  | 100.00                | 3               |
 * </pre>
 */
abstract class MembershipContractTest {

    /** Hook wariantu: punkt wejścia modułu członkostwa w danym kroku. */
    protected abstract MembershipCatalog newCatalog();

    private static Map<String, Object> row(String type, int users) {
        return Map.of("customer_id", "C1", "type", type, "users", users);
    }

    @Nested
    @DisplayName("reguły dla każdego rodzaju")
    class Rules {
        @ParameterizedTest(name = "{0} z {1} użytkownikami płaci {2}")
        @CsvSource({"BASIC, 1, 0.00", "PLUS, 1, 19.99", "BUSINESS, 3, 36.00"})
        @DisplayName("opłata miesięczna")
        void monthlyFee(String type, int users, String fee) {
            assertEquals(new BigDecimal(fee), newCatalog().monthlyFee(row(type, users)));
        }

        @ParameterizedTest(name = "{0}: darmowa dostawa od {1}")
        @CsvSource({"BASIC, 200.00", "PLUS, 0.00", "BUSINESS, 100.00"})
        @DisplayName("próg darmowej dostawy")
        void freeShippingThreshold(String type, String threshold) {
            assertEquals(new BigDecimal(threshold), newCatalog().freeShippingThreshold(row(type, 1)));
        }

        /** Mnożnik BASIC pochodzi w start z gałęzi „w pozostałych przypadkach” łańcucha if - łatwo go pominąć. */
        @ParameterizedTest(name = "{0}: mnożnik {1}")
        @CsvSource({"BASIC, 1", "PLUS, 2", "BUSINESS, 3"})
        @DisplayName("mnożnik punktów")
        void pointsMultiplier(String type, int multiplier) {
            assertEquals(multiplier, newCatalog().pointsMultiplier(row(type, 1)));
        }

        /**
         * Charakteryzacja: firma bez użytkowników płaci 0.00 (z dwoma miejscami po przecinku). Utrwalamy,
         * nie poprawiamy. Skrót {@code if (users == 0) return BigDecimal.ZERO} zmieniłby skalę wyniku.
         */
        @Test
        @DisplayName("BUSINESS z 0 użytkowników płaci 0.00")
        void businessWithoutUsersPaysNothing() {
            assertEquals(new BigDecimal("0.00"), newCatalog().monthlyFee(row("BUSINESS", 0)));
        }
    }

    @Nested
    @DisplayName("nieznany rodzaj w bazie")
    class UnknownType {
        /**
         * Łapie „uporządkowanie” mappera przez {@code switch} na napisie z własnym komunikatem albo z gałęzią
         * {@code default -> new Basic(...)}. Rodzaj błędu i komunikat należą do zachowania.
         */
        @Test
        @DisplayName("nieznany kod GOLD kończy się tym samym wyjątkiem co w start, dla każdej reguły")
        void unknownTypeFailsLikeBefore() {
            String expected = "No enum constant pl.training.workshop.m6.s02_polymorphism.MembershipType.GOLD";
            var fee = assertThrows(IllegalArgumentException.class, () -> newCatalog().monthlyFee(row("GOLD", 1)));
            assertEquals(expected, fee.getMessage());
            var points = assertThrows(IllegalArgumentException.class,
                    () -> newCatalog().pointsMultiplier(row("GOLD", 1)));
            assertEquals(expected, points.getMessage());
        }
    }
}
