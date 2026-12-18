package pl.training.exercises.m4.ex03_reservations;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex03_reservations.solution.PerishableStockPolicy;
import pl.training.exercises.m4.ex03_reservations.solution.ReservationService;
import pl.training.exercises.m4.ex03_reservations.solution.StockPolicy;

@DisplayName("m4/ex03 solution")
final class SolutionTest extends ReservationsContractTest {
    @Override
    protected Reservations newReservations() {
        return new ReservationService();
    }

    @Override
    protected ReorderPolicy newStandardPolicy() {
        return new StockPolicy();
    }

    @Override
    protected ReorderPolicy newPerishablePolicy() {
        return new PerishableStockPolicy();
    }
}
