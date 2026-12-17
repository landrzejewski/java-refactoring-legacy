package pl.training.exercises.m4.ex03_restaurant.solution;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m4.ex03_restaurant.Reservation;
import pl.training.exercises.m4.ex03_restaurant.ReservationBook;

public class Restaurant implements ReservationBook {

    private static final LocalTime OPENING = LocalTime.of(12, 0);
    private static final LocalTime LAST_SEATING = LocalTime.of(20, 0);

    private final List<Table> tables = new ArrayList<>();
    private final Map<String, Integer> tableByReservation = new HashMap<>();
    private int lastNumber;

    @Override
    public void addTable(int number, int seats, boolean outdoor) {
        if (tableWithNumber(number) != null) {
            throw new IllegalArgumentException("Stolik " + number + " juz istnieje");
        }
        tables.add(new Table(number, seats, outdoor));
    }

    @Override
    public List<Integer> freeTables(int people, LocalDateTime start) {
        List<Integer> result = new ArrayList<>();
        for (Table table : tables) {
            if (canBeReserved(table, people, start)) {
                result.add(table.number());
            }
        }
        return result;
    }

    @Override
    public Reservation reserve(int tableNumber, String guest, int people, LocalDateTime start) {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Brak nazwiska goscia");
        }
        Table table = existingTable(tableNumber);
        if (!canBeReserved(table, people, start)) {
            throw new IllegalStateException("Stolik " + tableNumber + " nie jest dostepny " + start);
        }
        String id = nextId();
        Reservation reservation = new Reservation(id, tableNumber, guest, people, start);
        table.add(reservation);
        tableByReservation.put(id, tableNumber);
        return reservation;
    }

    @Override
    public void cancel(String reservationId) {
        Integer tableNumber = tableByReservation.get(reservationId);
        if (tableNumber == null) {
            throw new IllegalArgumentException("Nie ma rezerwacji " + reservationId);
        }
        existingTable(tableNumber).remove(reservationId);
        tableByReservation.remove(reservationId);
    }

    @Override
    public List<Reservation> reservations(int tableNumber) {
        return existingTable(tableNumber).reservations();
    }

    private boolean canBeReserved(Table table, int people, LocalDateTime start) {
        return isSeatingTime(start) && table.hasRoomFor(people) && table.isOpenIn(start) && table.isFreeAt(start);
    }

    private static boolean isSeatingTime(LocalDateTime start) {
        LocalTime time = start.toLocalTime();
        return !time.isBefore(OPENING) && !time.isAfter(LAST_SEATING);
    }

    private Table existingTable(int number) {
        Table table = tableWithNumber(number);
        if (table == null) {
            throw new IllegalArgumentException("Nie ma stolika " + number);
        }
        return table;
    }

    private Table tableWithNumber(int number) {
        for (Table table : tables) {
            if (table.number() == number) {
                return table;
            }
        }
        return null;
    }

    private String nextId() {
        lastNumber++;
        return "R" + lastNumber;
    }
}
