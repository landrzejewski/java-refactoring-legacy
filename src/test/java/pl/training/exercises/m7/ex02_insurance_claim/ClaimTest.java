package pl.training.exercises.m7.ex02_insurance_claim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class ClaimTest {

    @Nested
    class Start extends ClaimContract {
        @Override
        protected ClaimDesk desk(List<Policy> policies) {
            return new pl.training.exercises.m7.ex02_insurance_claim.start.ClaimHandler(policies);
        }
    }

    /**
     * Poza kontraktem rozwiązanie ma kontrole warunków wstępnych (krok 5 briefu). To zmiana zachowania dla błędnych
     * danych, więc testy są tylko tutaj. Gdy dodasz kontrole w {@code start}, skopiuj te testy do grupy {@code Start}.
     */
    @Nested
    class Solution extends ClaimContract {
        @Override
        protected ClaimDesk desk(List<Policy> policies) {
            return new pl.training.exercises.m7.ex02_insurance_claim.solution.ClaimHandler(policies);
        }

        @Test
        void missingRequestIsRejectedWithException() {
            ClaimDesk desk = desk(List.of(homePolicy()));

            assertThrows(IllegalArgumentException.class, () -> desk.submit(null));
            assertEquals(List.of(), desk.journal());
        }

        @ParameterizedTest(name = "wartość {0}")
        @ValueSource(strings = {"0.00", "-100.00"})
        void nonPositiveAmountIsRejectedBeforeAnyDecision(String amount) {
            ClaimDesk desk = desk(List.of(homePolicy()));

            assertThrows(IllegalArgumentException.class, () -> desk.submit(fireClaim().amount(amount).toRequest()));
            assertEquals(List.of(), desk.journal());
        }

        @Test
        void missingAmountIsRejectedWithException() {
            ClaimDesk desk = desk(List.of(homePolicy()));

            assertThrows(IllegalArgumentException.class, () -> desk.submit(fireClaim().amount(null).toRequest()));
        }

        @Test
        void reportBeforeIncidentIsRejectedWithException() {
            ClaimDesk desk = desk(List.of(homePolicy()));

            assertThrows(IllegalArgumentException.class,
                    () -> desk.submit(fireClaim().dates(INCIDENT, INCIDENT.minusDays(1)).toRequest()));
            assertEquals(List.of(), desk.journal());
        }

        @Test
        void missingDatesAreRejectedWithException() {
            ClaimDesk desk = desk(List.of(homePolicy()));
            LocalDate noDate = null;

            assertThrows(IllegalArgumentException.class, () -> desk.submit(fireClaim().dates(noDate, INCIDENT).toRequest()));
            assertThrows(IllegalArgumentException.class, () -> desk.submit(fireClaim().dates(INCIDENT, noDate).toRequest()));
        }
    }
}
