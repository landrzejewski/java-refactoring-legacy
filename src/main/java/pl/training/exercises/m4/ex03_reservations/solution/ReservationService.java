package pl.training.exercises.m4.ex03_reservations.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex03_reservations.OrderItem;
import pl.training.exercises.m4.ex03_reservations.Reservations;

/**
 * Rozwiązanie: prywatne {@code release} wklejone do {@code cancel}. Parametr {@code Integer sku} wybierał
 * {@code remove(Object)}. Wklejone {@code item.sku()} jest typu {@code int} i bez {@code Integer.valueOf}
 * wybrałoby {@code remove(int index)}.
 */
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
        reservedSkus.remove(Integer.valueOf(item.sku()));
    }

    @Override
    public List<Integer> reservedSkus() {
        return List.copyOf(reservedSkus);
    }
}
