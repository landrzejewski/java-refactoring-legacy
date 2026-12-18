package pl.training.workshop.m2.s06_coverage_mutation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pełny zestaw zachowania {@code refund} - efekt pracy nad testami opisanej w README: od testu bez asercji
 * ze slajdu, przez asercję wyniku, do obu stron każdej granicy (14/15, 30/31) i przypadku „kwota mniejsza
 * od opłaty”. Wartości są porównywane przez {@code equals}, więc liczy się też skala (40.000, a nie 40.00).
 *
 * <p>Tabela {@link #CASES} jest wspólna z {@code MutantKillTest}: każdy mutant musi oblać co najmniej jeden
 * przypadek.
 */
abstract class RefundPolicyContractTest {
    record RefundCase(String name, int days, String paid, String expected) {
        BigDecimal paidAmount() {
            return new BigDecimal(paid);
        }

        BigDecimal expectedAmount() {
            return new BigDecimal(expected);
        }
    }

    static final RefundCase EARLY = new RefundCase("10 dni: pełna kwota minus opłata", 10, "100.00", "90.00");
    static final RefundCase DAY_14 = new RefundCase("14 dni: jeszcze pełna kwota", 14, "100.00", "90.00");
    static final RefundCase DAY_15 = new RefundCase("15 dni: już połowa minus opłata", 15, "100.00", "40.000");
    static final RefundCase DAY_30 = new RefundCase("30 dni: jeszcze połowa", 30, "100.00", "40.000");
    static final RefundCase DAY_31 = new RefundCase("31 dni: nic", 31, "100.00", "0");
    static final RefundCase DAY_40 = new RefundCase("40 dni (przypadek ze slajdu): nic", 40, "100.00", "0");
    static final RefundCase BELOW_FEE = new RefundCase("kwota mniejsza od opłaty: 0, nie minus", 5, "8.00", "0");
    static final RefundCase HALF_BELOW_FEE = new RefundCase("połowa mniejsza od opłaty: 0", 20, "15.00", "0");
    static final RefundCase EQUAL_TO_FEE = new RefundCase("kwota równa opłacie: 0.00 (skala z odejmowania)", 5,
            "10.00", "0.00");

    static final List<RefundCase> CASES = List.of(
            EARLY, DAY_14, DAY_15, DAY_30, DAY_31, DAY_40, BELOW_FEE, HALF_BELOW_FEE, EQUAL_TO_FEE);

    /** Hook wariantu: polityka zwrotów danego kroku. */
    protected abstract RefundRules newPolicy();

    private void check(RefundCase c) {
        assertEquals(c.expectedAmount(), newPolicy().refund(c.days(), c.paidAmount()), c.name());
    }

    @Test
    @DisplayName("10 dni: 100.00 -> 90.00")
    void earlyReturn() {
        check(EARLY);
    }

    /** Zabija mutanta {@code > 14} -> {@code >= 14}. */
    @Test
    @DisplayName("granica 14/15 dni: 90.00 i 40.000")
    void fullRefundBoundary() {
        check(DAY_14);
        check(DAY_15);
    }

    /** Zabija mutanta {@code > 30} -> {@code >= 30}. Mutanta {@code > 30} -> {@code >= 31} nie zabije nic. */
    @Test
    @DisplayName("granica 30/31 dni: 40.000 i 0")
    void returnWindowBoundary() {
        check(DAY_30);
        check(DAY_31);
    }

    @Test
    @DisplayName("40 dni: 0 - przypadek z testu bez asercji, tym razem z asercją")
    void slideCaseWithAssertion() {
        check(DAY_40);
    }

    /** Zabija mutanta z usuniętym {@code max(ZERO)}. */
    @Test
    @DisplayName("kwota mniejsza od opłaty: 0, także po połowie")
    void neverNegative() {
        check(BELOW_FEE);
        check(HALF_BELOW_FEE);
    }

    /** Łapie „uproszczenie” do {@code signum() <= 0 ? ZERO : ...}, które zwraca 0 zamiast 0.00. */
    @Test
    @DisplayName("kwota równa opłacie: 0.00 ze skalą 2")
    void equalToFeeKeepsScale() {
        check(EQUAL_TO_FEE);
    }

    /** Łapie guard clause bez {@code requireNonNull}: zwróciłby 0 zamiast wyjątku. */
    @Test
    @DisplayName("brak kwoty: NullPointerException także po 30 dniach")
    void nullPaidThrows() {
        assertThrows(NullPointerException.class, () -> newPolicy().refund(40, null));
        assertThrows(NullPointerException.class, () -> newPolicy().refund(5, null));
    }
}
