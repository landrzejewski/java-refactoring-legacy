package pl.training.exercises.m1.ex01_returns_findings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia: testy charakteryzujące {@code ReturnsDesk} i sprawdzenie klasyfikacji obserwacji O1-O5.
 *
 * <p>Testy klasyfikacji są pomijane (skipped), dopóki {@code ReturnsDeskFindings.all()} zwraca pustą mapę.
 * Testów granic 14/15 i 30/31 dni celowo tu brak - napisz je sam (wzorzec: {@code SolutionTest}).
 */
abstract class ReturnsDeskContractTest {
    private static final BigDecimal PAID = new BigDecimal("1128.51");
    private static final BigDecimal CATALOG = new BigDecimal("1299.99");

    protected abstract RefundCalculation desk();

    protected abstract Map<Observation, Finding> findings();

    private BigDecimal refund(int days, boolean damaged) {
        return desk().refund(PAID, CATALOG, 1, days, damaged);
    }

    @Nested
    @DisplayName("testy charakteryzujące")
    class Characterization {
        /** Utrwala defekt O1. Nie naprawiaj go w tym ćwiczeniu - naprawa to osobna decyzja i osobny commit. */
        @Test
        @DisplayName("DEFEKT O1: zwrot liczony z ceny katalogowej, nie zapłaconej - utrwalony")
        void refundUsesCatalogPrice() {
            assertEquals("1299.99", refund(3, false).toPlainString());
        }

        @Test
        @DisplayName("do 14 dni pełna wartość")
        void refundFullWithinFourteenDays() {
            assertEquals("2599.98", desk().refund(PAID, CATALOG, 2, 7, false).toPlainString());
        }

        @Test
        @DisplayName("od 15. do 30. dnia połowa wartości minus 10.00 zł")
        void refundHalfMinusFeeAfterFourteenDays() {
            assertEquals("640.00", refund(20, false).toPlainString());
        }

        @Test
        @DisplayName("połowa minus opłata nie schodzi poniżej zera")
        void refundNeverNegative() {
            assertEquals("0.00", desk().refund(new BigDecimal("15.00"), new BigDecimal("15.00"), 1, 20, false)
                    .toPlainString());
        }

        @Test
        @DisplayName("po 30 dniach zwrot 0.00")
        void noRefundAfterThirtyDays() {
            assertEquals("0.00", refund(45, false).toPlainString());
        }

        @Test
        @DisplayName("RYZYKO O5: towar uszkodzony - pełny zwrot nawet po 60 dniach")
        void damagedItemRefundedInFullAfterSixtyDays() {
            assertEquals("1299.99", refund(60, true).toPlainString());
        }

        @Test
        @DisplayName("informacja dla klienta podaje opłatę 10.00 zł (druga kopia opłaty - O4)")
        void noticeRepeatsHandlingFee() {
            assertEquals("Do 14 dni zwracamy całą kwotę. Od 15. do 30. dnia zwracamy połowę wartości "
                    + "pomniejszoną o 10.00 zł opłaty manipulacyjnej.", desk().customerNotice());
        }
    }

    @Nested
    @DisplayName("klasyfikacja obserwacji (pomijana, dopóki ReturnsDeskFindings jest puste)")
    class Classification {
        @BeforeEach
        void requireFindings() {
            assumeFalse(findings().isEmpty(), "uzupełnij ReturnsDeskFindings.all()");
        }

        @Test
        @DisplayName("każda z pięciu obserwacji ma ustalenie")
        void everyObservationClassified() {
            assertEquals(Observation.values().length, findings().size());
        }

        @Test
        @DisplayName("O1 to DEFEKT - zachowanie niezgodne z regulaminem, a nie zapach")
        void catalogPriceIsDefect() {
            assertEquals(FindingKind.DEFECT, findings().get(Observation.O1).kind());
        }

        @Test
        @DisplayName("O2 to ZAPACH - hipoteza do zbadania, nie dowód problemu")
        void longParameterListIsSmell() {
            assertEquals(FindingKind.SMELL, findings().get(Observation.O2).kind());
        }

        @Test
        @DisplayName("O3 to OGRANICZENIE - ustawa, na którą zespół nie ma wpływu; to nie dług")
        void fourteenDaysIsConstraint() {
            assertEquals(FindingKind.CONSTRAINT, findings().get(Observation.O3).kind());
        }

        @Test
        @DisplayName("O4 to DŁUG - powtarzalny koszt zmian z dowodem w zgłoszeniu")
        void duplicatedFeeIsDebt() {
            assertEquals(FindingKind.DEBT, findings().get(Observation.O4).kind());
        }

        @Test
        @DisplayName("O5 to RYZYKO (wiedzy) - zdarzenie, które może przynieść szkodę")
        void singleExpertIsRisk() {
            assertEquals(FindingKind.RISK, findings().get(Observation.O5).kind());
        }
    }

    @Test
    @DisplayName("ustalenie bez dowodu nie powstaje")
    void findingWithoutEvidenceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Finding(FindingKind.SMELL, "fakt", "kontekst", "konsekwencja", ""));
    }
}
