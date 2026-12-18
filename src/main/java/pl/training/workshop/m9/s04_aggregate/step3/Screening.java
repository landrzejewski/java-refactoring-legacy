package pl.training.workshop.m9.s04_aggregate.step3;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Krok 3: agregat seansu z numerem wersji, z którą został wczytany. Reguły są takie same jak w kroku 2.
 * Wersja nie jest regułą biznesową, tylko informacją dla repozytorium.
 */
public final class Screening {
    private static final int ROWS = 3;
    private static final int SEATS_PER_ROW = 4;
    private static final int LIMIT_PER_CUSTOMER = 6;

    private final String id;
    private final int version;
    private final Map<String, String> customerBySeat;

    public Screening(String id, Map<String, String> customerBySeat, int version) {
        this.id = id;
        this.version = version;
        this.customerBySeat = new TreeMap<>(customerBySeat);
    }

    public String id() {
        return id;
    }

    /** Wersja, którą odczytano z bazy. Repozytorium porówna ją przy zapisie. */
    public int version() {
        return version;
    }

    public void occupy(String customer, List<String> seats) {
        for (String seat : seats) {
            if (!exists(seat)) {
                throw new ReservationRefused("no such seat " + seat);
            }
            if (customerBySeat.containsKey(seat)) {
                throw new ReservationRefused("seat taken " + seat);
            }
        }
        long already = customerBySeat.values().stream().filter(customer::equals).count();
        if (already + seats.size() > LIMIT_PER_CUSTOMER) {
            throw new ReservationRefused("limit " + LIMIT_PER_CUSTOMER + " seats");
        }
        seats.forEach(seat -> customerBySeat.put(seat, customer));
    }

    public void release(List<String> seats) {
        seats.forEach(customerBySeat::remove);
    }

    public Map<String, String> customerBySeat() {
        return Map.copyOf(customerBySeat);
    }

    public List<String> takenSeats() {
        return List.copyOf(customerBySeat.keySet());
    }

    private static boolean exists(String seat) {
        return seat.charAt(0) - 'A' < SEATS_PER_ROW && Integer.parseInt(seat.substring(1)) <= ROWS;
    }
}
