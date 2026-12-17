package pl.training.exercises.m4.ex03_restaurant.solution;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex03_restaurant.Reservation;

public class Table {

    private static final int VISIT_MINUTES = 120;
    private static final int LARGE_TABLE_SEATS = 6;
    private static final int GARDEN_FIRST_MONTH = 5;
    private static final int GARDEN_LAST_MONTH = 9;

    private final int number;
    private final int seats;
    private final boolean outdoor;
    private final List<Reservation> reservations = new ArrayList<>();

    public Table(int number, int seats, boolean outdoor) {
        this.number = number;
        this.seats = seats;
        this.outdoor = outdoor;
    }

    public int number() {
        return number;
    }

    public List<Reservation> reservations() {
        return List.copyOf(reservations);
    }

    public void add(Reservation reservation) {
        reservations.add(reservation);
    }

    public void remove(String reservationId) {
        reservations.removeIf(reservation -> reservation.id().equals(reservationId));
    }

    public boolean hasRoomFor(int people) {
        return people >= 1 && people <= seats && (!isLarge() || fillsAtLeastHalf(people));
    }

    public boolean isOpenIn(LocalDateTime start) {
        return !outdoor || isGardenSeason(start.getMonthValue());
    }

    public boolean isFreeAt(LocalDateTime start) {
        return reservations.stream().noneMatch(reservation -> overlaps(reservation.start(), start));
    }

    private boolean isLarge() {
        return seats >= LARGE_TABLE_SEATS;
    }

    private boolean fillsAtLeastHalf(int people) {
        return people * 2 >= seats;
    }

    private static boolean isGardenSeason(int month) {
        return month >= GARDEN_FIRST_MONTH && month <= GARDEN_LAST_MONTH;
    }

    private static boolean overlaps(LocalDateTime booked, LocalDateTime requested) {
        return requested.isBefore(booked.plusMinutes(VISIT_MINUTES))
                && booked.isBefore(requested.plusMinutes(VISIT_MINUTES));
    }
}
