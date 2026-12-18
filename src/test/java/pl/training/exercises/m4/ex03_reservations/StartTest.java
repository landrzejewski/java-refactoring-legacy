package pl.training.exercises.m4.ex03_reservations;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex03_reservations.start.PerishableStockPolicy;
import pl.training.exercises.m4.ex03_reservations.start.ReservationService;
import pl.training.exercises.m4.ex03_reservations.start.StockPolicy;

@DisplayName("m4/ex03 start")
final class StartTest extends ReservationsContractTest {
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
