package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Krok 2: agregat seansu pamięta tylko to, czego wymagają jego niezmienniki, czyli kto zajmuje które miejsce.
 * Limit na klienta liczy z tej mapy, więc nie potrzebuje listy rezerwacji.
 *
 * <p>Kompromis: konstruktor jest publiczny, bo repozytorium odtwarza z niego agregat. Ktoś mógłby nim zbudować seans
 * w stanie łamiącym reguły. W prawdziwym kodzie robi to tylko warstwa dostępu do danych.
 */
public final class Screening {
    private static final int ROWS = 3;
    private static final int SEATS_PER_ROW = 4;
    private static final int LIMIT_PER_CUSTOMER = 6;

    private final String id;
    private final Map<String, String> customerBySeat;

    public Screening(String id, Map<String, String> customerBySeat) {
        this.id = id;
        this.customerBySeat = new TreeMap<>(customerBySeat);
    }

    public String id() {
        return id;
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
        // limit liczony z zajętych miejsc, a nie z listy rezerwacji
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
