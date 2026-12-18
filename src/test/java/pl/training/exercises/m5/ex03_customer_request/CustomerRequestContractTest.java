package pl.training.exercises.m5.ex03_customer_request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Zwroty, reklamacje i biuro obsługi. Wspólne dla start (Twój kod) i solution. */
abstract class CustomerRequestContractTest {
    private static final LocalDate SUBMITTED = LocalDate.of(2026, 12, 1);

    protected abstract ServiceRequest newReturn(String id, LocalDate submittedOn);

    protected abstract ServiceRequest newComplaint(String id, LocalDate submittedOn, boolean warranty);

    protected abstract RequestDeskOperations newDesk();

    private List<ServiceRequest> bothKinds() {
        return List.of(newReturn("1", SUBMITTED), newComplaint("2", SUBMITTED, false));
    }

    @Nested
    @DisplayName("sygnatury")
    class References {
        @Test
        void returnHasZwPrefix() {
            assertEquals("ZW/123", newReturn("123", SUBMITTED).reference());
        }

        @Test
        void complaintHasRkPrefix() {
            assertEquals("RK/77", newComplaint("77", SUBMITTED, false).reference());
        }

        /** Łapie liczenie sygnatury w konstruktorze klasy bazowej: pole {@code warranty} ma tam jeszcze wartość false. */
        @Test
        @DisplayName("reklamacja z gwarancji ma prefiks RK-G")
        void warrantyComplaintHasRkgPrefix() {
            assertEquals("RK-G/78", newComplaint("78", SUBMITTED, true).reference());
        }
    }

    /** Dwie kopie {@code isOverdue} liczą to samo różnie. Łapie ujednolicenie, które przesuwa granicę o dzień. */
    @Nested
    @DisplayName("termin 14 dni")
    class Deadline {
        @Test
        @DisplayName("14. dzień po złożeniu nie jest zaległy (oba rodzaje)")
        void dayFourteenIsNotOverdue() {
            for (ServiceRequest request : bothKinds()) {
                assertFalse(request.isOverdue(SUBMITTED.plusDays(14)), request.reference());
            }
        }

        @Test
        @DisplayName("15. dzień po złożeniu jest zaległy (oba rodzaje)")
        void dayFifteenIsOverdue() {
            for (ServiceRequest request : bothKinds()) {
                assertTrue(request.isOverdue(SUBMITTED.plusDays(15)), request.reference());
            }
        }
    }

    @Nested
    @DisplayName("kolejka biura")
    class Desk {
        /**
         * Łapie zły wybór przeciążenia: {@code register(CustomerRequest)} obok {@code register(ComplaintRequest)}.
         * {@code submit} trzymające zgłoszenie w zmiennej typu bazowego wybiera wersję ogólną i reklamacja traci
         * pierwszeństwo.
         */
        @Test
        @DisplayName("reklamacja złożona po zwrocie jest obsłużona pierwsza")
        void complaintIsHandledBeforeEarlierReturn() {
            RequestDeskOperations desk = newDesk();
            desk.submit(new RequestForm(false, false, "10", SUBMITTED));
            desk.submit(new RequestForm(true, true, "11", SUBMITTED));
            assertEquals(Optional.of("RK-G/11"), desk.takeNext());
            assertEquals(Optional.of("ZW/10"), desk.takeNext());
            assertEquals(Optional.empty(), desk.takeNext());
        }

        @Test
        @DisplayName("w obrębie rodzaju obowiązuje kolejność złożenia")
        void sameKindIsFirstInFirstOut() {
            RequestDeskOperations desk = newDesk();
            desk.submit(new RequestForm(false, false, "1", SUBMITTED));
            desk.submit(new RequestForm(true, false, "2", SUBMITTED));
            desk.submit(new RequestForm(false, false, "3", SUBMITTED));
            desk.submit(new RequestForm(true, false, "4", SUBMITTED));
            assertEquals(List.of("RK/2", "RK/4", "ZW/1", "ZW/3"),
                    List.of(desk.takeNext().orElseThrow(), desk.takeNext().orElseThrow(),
                            desk.takeNext().orElseThrow(), desk.takeNext().orElseThrow()));
        }
    }
}
