package pl.training.exercises.m4.ex03_reservations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Rezerwacje i zamawianie towaru, wspólne dla start (Twój kod) i solution. */
abstract class ReservationsContractTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    protected abstract Reservations newReservations();

    protected abstract ReorderPolicy newStandardPolicy();

    protected abstract ReorderPolicy newPerishablePolicy();

    private Reservations reserved(int... skus) {
        Reservations reservations = newReservations();
        for (int sku : skus) {
            reservations.reserve(new OrderItem(sku, 1));
        }
        return reservations;
    }

    /** Łapie wklejenie {@code release} bez zachowania typu: {@code remove(item.sku())} usuwa indeks 2, czyli SKU 7. */
    @Test
    @DisplayName("anulowanie SKU 2 z rezerwacji [5, 2, 7] zostawia [5, 7]")
    void cancelRemovesSkuNotIndex() {
        Reservations reservations = reserved(5, 2, 7);
        reservations.cancel(new OrderItem(2, 1));
        assertEquals(List.of(5, 7), reservations.reservedSkus());
    }

    @Test
    @DisplayName("anulowanie SKU, którego nie ma w rezerwacjach, niczego nie zmienia")
    void cancelOfUnknownSkuChangesNothing() {
        Reservations reservations = reserved(5, 7);
        reservations.cancel(new OrderItem(1, 1));
        assertEquals(List.of(5, 7), reservations.reservedSkus());
    }

    @Test
    @DisplayName("towar zwykły: mniej niż 10 sztuk to zamówienie u dostawcy")
    void standardPolicyReordersBelowTen() {
        assertTrue(newStandardPolicy().needsReorder(new StockItem(5, 9, TODAY.plusDays(1)), TODAY));
        assertFalse(newStandardPolicy().needsReorder(new StockItem(5, 10, TODAY.plusDays(1)), TODAY));
    }

    /** Łapie wklejenie bazowego {@code isLowStock} do {@code needsReorder}: towar z krótką datą traci swoją regułę. */
    @Test
    @DisplayName("towar krótkoterminowy: 20 sztuk, ale 2 dni do końca daty - zamawiamy")
    void perishablePolicyUsesOverriddenRule() {
        ReorderPolicy policy = newPerishablePolicy();
        assertTrue(policy.needsReorder(new StockItem(8, 20, TODAY.plusDays(2)), TODAY));
    }

    @Test
    @DisplayName("towar krótkoterminowy: 20 sztuk i 3 dni do końca daty - jeszcze nie")
    void perishablePolicyThreeDaysIsEnough() {
        assertFalse(newPerishablePolicy().needsReorder(new StockItem(8, 20, TODAY.plusDays(3)), TODAY));
    }
}
