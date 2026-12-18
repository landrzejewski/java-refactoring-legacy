package pl.training.workshop.m1.s03_debt_register.register;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Rejestr długu (slajd 1.3). Część kontraktu sceny, a nie wariantów - dlatego zwykła klasa testowa,
 * bez dziedziczenia. Decyzja wynika z porównania odsetek w przewidywalnym okresie z kapitałem.
 */
@DisplayName("m1/s03 rejestr długu")
class DebtItemTest {

    private static DebtItem item(double min, double max, double interestPerChange, OptionalInt changes) {
        return new DebtItem("opis", "dowód", min, max, interestPerChange, changes, "właściciel");
    }

    @Test
    @DisplayName("przykład ze slajdu: 0,6 dnia odsetek x 5 zmian x 4 kwartały = 12 >= 7 -> SPŁATA")
    void slideExampleIsRepaid() {
        assertEquals(12.0, ShopDebtRegister.LOYALTY_RULE_COPIES.interestOverHorizon(), 1e-9);
        assertEquals(Strategy.REPAY, ShopDebtRegister.LOYALTY_RULE_COPIES.decide());
    }

    @Test
    @DisplayName("wysoka ekspozycja: odsetki pokrywają nawet pesymistyczny kapitał -> SPŁATA")
    void highExposureIsRepaid() {
        assertEquals(Strategy.REPAY, item(2, 5, 0.5, OptionalInt.of(3)).decide());
    }

    /** Odsetki narastają tylko tam, gdzie kod jest zmieniany. Łapie decyzję opartą na samym kapitale. */
    @Test
    @DisplayName("zero planowanych zmian -> TOLEROWANIE, nawet przy dużych odsetkach na zmianę")
    void noChangesIsTolerated() {
        assertEquals(Strategy.TOLERATE, item(1, 2, 10, OptionalInt.of(0)).decide());
    }

    @Test
    @DisplayName("nieznana ekspozycja -> OBSERWACJA (sygnał i termin ponownej oceny)")
    void unknownExposureIsObserved() {
        assertEquals(Strategy.OBSERVE, item(1, 2, 10, OptionalInt.empty()).decide());
    }

    @Test
    @DisplayName("odsetki między min a max kapitału -> OGRANICZENIE (testy, izolacja)")
    void uncertainPaybackIsContained() {
        assertEquals(Strategy.CONTAIN, item(3, 6, 0.5, OptionalInt.of(2)).decide());
    }

    @Test
    @DisplayName("niskie odsetki -> TOLEROWANIE")
    void lowInterestIsTolerated() {
        assertEquals(Strategy.TOLERATE, item(5, 8, 0.1, OptionalInt.of(2)).decide());
    }

    /**
     * SonarQube podaje dług jako sumę kapitału. Dwie pozycje o tym samym kapitale mogą jednak wymagać
     * zupełnie innych decyzji - o koszcie decydują odsetki i ekspozycja.
     */
    @Test
    @DisplayName("ten sam kapitał, różne odsetki -> różne decyzje (kapitał bez odsetek nie wystarcza)")
    void sameCapitalDifferentDecision() {
        assertEquals(Strategy.REPAY, item(4, 7, 0.6, OptionalInt.of(5)).decide());
        assertEquals(Strategy.TOLERATE, item(4, 7, 0.6, OptionalInt.of(1)).decide());
    }

    @Test
    @DisplayName("kapitał musi być przedziałem min <= max")
    void principalMustBeRange() {
        var error = assertThrows(IllegalArgumentException.class, () -> item(7, 4, 0.6, OptionalInt.of(5)));
        assertTrue(error.getMessage().contains("przedział"));
    }

    @Test
    @DisplayName("pozycja bez dowodu odsetek nie powstaje")
    void evidenceIsRequired() {
        assertThrows(IllegalArgumentException.class,
                () -> new DebtItem("opis", " ", 1, 2, 0.5, OptionalInt.of(1), "właściciel"));
    }

    @Test
    @DisplayName("obejścia nie da się wyliczyć z rejestru - decide() go nie zwraca")
    void workAroundNeedsHumanDecision() {
        for (int changes = 0; changes <= 10; changes++) {
            for (double interest = 0; interest <= 3; interest += 0.5) {
                assertTrue(item(1, 4, interest, OptionalInt.of(changes)).decide() != Strategy.WORK_AROUND);
            }
        }
    }
}
