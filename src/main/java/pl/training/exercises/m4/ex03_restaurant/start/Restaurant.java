package pl.training.exercises.m4.ex03_restaurant.start;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m4.ex03_restaurant.Reservation;
import pl.training.exercises.m4.ex03_restaurant.ReservationBook;

public class Restaurant implements ReservationBook {

    public static final LocalTime OPENING = LocalTime.of(12, 0);
    public static final LocalTime LAST_SEATING = LocalTime.of(20, 0);
    public static final int VISIT_MINUTES = 120;
    public static final int LARGE_TABLE_SEATS = 6;
    public static final int GARDEN_FIRST_MONTH = 5;
    public static final int GARDEN_LAST_MONTH = 9;

    public List<Table> tables = new ArrayList<>();
    public Map<String, Integer> tableByReservation = new HashMap<>();
    public int lastNumber;

    @Override
    public void addTable(int number, int seats, boolean outdoor) {
        Table existing = findTable(number);
        if (existing != null) {
            throw new IllegalArgumentException("Stolik " + number + " juz istnieje");
        }
        Table table = new Table();
        table.number = number;
        table.seats = seats;
        table.outdoor = outdoor;
        tables.add(table);
    }

    @Override
    public List<Integer> freeTables(int people, LocalDateTime start) {
        List<Integer> result = new ArrayList<>();
        LocalTime time = start.toLocalTime();
        int month = start.getMonthValue();
        for (Table t : tables) {
            if (people >= 1 && people <= seatsOf(t) && (seatsOf(t) < LARGE_TABLE_SEATS || people * 2 >= seatsOf(t))
                    && !time.isBefore(OPENING) && !time.isAfter(LAST_SEATING)
                    && (!t.outdoor || month >= GARDEN_FIRST_MONTH && month <= GARDEN_LAST_MONTH)
                    && reservationsOf(t).stream().noneMatch(r -> start.isBefore(r.start().plusMinutes(VISIT_MINUTES))
                            && r.start().isBefore(start.plusMinutes(VISIT_MINUTES)))) {
                result.add(t.number);
            }
        }
        return result;
    }

    @Override
    public Reservation reserve(int tableNumber, String guest, int people, LocalDateTime start) {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Brak nazwiska goscia");
        }
        Table table = findTable(tableNumber);
        if (table == null) {
            throw new IllegalArgumentException("Nie ma stolika " + tableNumber);
        }
        List<Integer> free = freeTables(people, start);
        boolean available = free.contains(tableNumber);
        if (!available) {
            throw new IllegalStateException("Stolik " + tableNumber + " nie jest dostepny " + start);
        }
        String id = nextId();
        Reservation reservation = new Reservation(id, tableNumber, guest, people, start);
        reservationsOf(table).add(reservation);
        tableByReservation.put(id, tableNumber);
        return reservation;
    }

    @Override
    public void cancel(String reservationId) {
        Integer tableNumber = tableByReservation.get(reservationId);
        if (tableNumber == null) {
            throw new IllegalArgumentException("Nie ma rezerwacji " + reservationId);
        }
        Table table = findTable(tableNumber);
        List<Reservation> list = reservationsOf(table);
        list.removeIf(r -> r.id().equals(reservationId));
        tableByReservation.remove(reservationId);
    }

    @Override
    public List<Reservation> reservations(int tableNumber) {
        Table table = findTable(tableNumber);
        if (table == null) {
            throw new IllegalArgumentException("Nie ma stolika " + tableNumber);
        }
        List<Reservation> result = reservationsOf(table);
        return result;
    }

    private Table findTable(int number) {
        return tableWithNumber(number);
    }

    private Table tableWithNumber(int number) {
        for (Table t : tables) {
            if (t.number == number) {
                return t;
            }
        }
        return null;
    }

    private int seatsOf(Table table) {
        return table.seats;
    }

    private List<Reservation> reservationsOf(Table table) {
        return table.getReservations();
    }

    private String nextId() {
        lastNumber++;
        return "R" + lastNumber;
    }
}
