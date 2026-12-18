package pl.training.exercises.m4.ex03_reservations.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex03_reservations.OrderItem;
import pl.training.exercises.m4.ex03_reservations.Reservations;

/** Rezerwacje magazynowe. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class ReservationService implements Reservations {
    private final List<Integer> reservedSkus = new ArrayList<>();

    public ReservationService() {
    }

    @Override
    public void reserve(OrderItem item) {
        reservedSkus.add(item.sku());
    }

    @Override
    public void cancel(OrderItem item) {
        release(item.sku());
    }

    @Override
    public List<Integer> reservedSkus() {
        return List.copyOf(reservedSkus);
    }

    private void release(Integer sku) {
        reservedSkus.remove(sku);
    }
}
