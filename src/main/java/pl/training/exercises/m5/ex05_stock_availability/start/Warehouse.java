package pl.training.exercises.m5.ex05_stock_availability.start;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Magazyn: przyjęcia, rezerwacje, wydania, lokalizacje, inwentaryzacja, dziennik ruchów. W prawdziwym systemie
 * około 30 metod, połączenie z bazą i czytnikami kodów. {@code StockReservationService} używa dwóch z nich.
 */
public class Warehouse {
    private final String code;
    private final Clock clock;
    private final Map<String, Integer> onHand = new HashMap<>();
    private final Map<String, Map<String, Integer>> reservations = new HashMap<>();
    private final Map<String, String> binLocations = new HashMap<>();
    private final List<String> movements = new ArrayList<>();
    private Instant lastMovementAt;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Warehouse(String code, Clock clock) {
        this.code = code;
        this.clock = clock;
    }

    public String code() {
        return code;
    }

    public void receive(String sku, int quantity) {
        onHand.merge(sku, quantity, Integer::sum);
        record("receive " + sku + " " + quantity);
    }

    /** Używane przez rezerwacje: ile sztuk można jeszcze zarezerwować. */
    public int available(String sku) {
        return onHand.getOrDefault(sku, 0) - reservedTotal(sku);
    }

    /** Używane przez rezerwacje. Rzuca wyjątek, gdy brakuje towaru - nic wtedy nie zmienia. */
    public void reserve(String orderId, String sku, int quantity) {
        if (available(sku) < quantity) {
            throw new IllegalStateException("insufficient stock for " + sku);
        }
        reservations.computeIfAbsent(orderId, id -> new HashMap<>()).merge(sku, quantity, Integer::sum);
        record("reserve " + orderId + " " + sku + " " + quantity);
    }

    public void release(String orderId) {
        reservations.remove(orderId);
        record("release " + orderId);
    }

    public void ship(String orderId) {
        Map<String, Integer> reserved = reservations.remove(orderId);
        if (reserved != null) {
            reserved.forEach((sku, quantity) -> onHand.merge(sku, -quantity, Integer::sum));
        }
        record("ship " + orderId);
    }

    public void assignBin(String sku, String bin) {
        binLocations.put(sku, bin);
    }

    public String binOf(String sku) {
        return binLocations.getOrDefault(sku, "PRZYJĘCIA");
    }

    public void relocate(String sku, String toBin) {
        record("relocate " + sku + " " + binOf(sku) + " -> " + toBin);
        binLocations.put(sku, toBin);
    }

    public void stocktake(String sku, int counted) {
        record("stocktake " + sku + " " + onHand.getOrDefault(sku, 0) + " -> " + counted);
        onHand.put(sku, counted);
    }

    public List<String> lowStockSkus(int threshold) {
        List<String> low = new ArrayList<>();
        for (String sku : new TreeSet<>(onHand.keySet())) {
            if (available(sku) < threshold) {
                low.add(sku);
            }
        }
        return low;
    }

    public List<String> movements() {
        return List.copyOf(movements);
    }

    public Instant lastMovementAt() {
        return lastMovementAt;
    }

    private int reservedTotal(String sku) {
        int total = 0;
        for (Map<String, Integer> order : reservations.values()) {
            total += order.getOrDefault(sku, 0);
        }
        return total;
    }

    private void record(String movement) {
        movements.add(movement);
        lastMovementAt = clock.instant();
    }
}
