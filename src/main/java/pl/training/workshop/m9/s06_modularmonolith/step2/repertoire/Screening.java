package pl.training.workshop.m9.s06_modularmonolith.step2.repertoire;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Krok 2: seans zamiast {@code Object[]} (Replace Array with Object). Sam pilnuje, które miejsca istnieją
 * i które są zajęte, więc rzutowania po indeksach znikają.
 *
 * <p>Kompromis: klasa i metody {@code take}, {@code release} są publiczne, bo sprzedaż dostaje seans przez
 * {@code Screenings.find}. Każdy moduł, który ma seans, może więc zmienić miejsca. Krok 4 to zamyka.
 * Sprawdzenie ({@code refusal}) i zmiana ({@code take}) to dwa wywołania: w jednym wątku to bezpieczne.
 */
public final class Screening {
    private final String title;
    private final int format;
    private final LocalDateTime start;
    private final int rows;
    private final int seatsPerRow;
    private final int vipFromRow;
    private final Set<String> taken = new HashSet<>();

    Screening(String title, int format, LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        this.title = title;
        this.format = format;
        this.start = start;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.vipFromRow = vipFromRow;
    }

    public String title() {
        return title;
    }

    public int format() {
        return format;
    }

    public LocalDateTime start() {
        return start;
    }

    public int vipFromRow() {
        return vipFromRow;
    }

    /** Powód, dla którego nie można zająć miejsc, albo null, gdy wszystkie są dostępne. */
    public String refusal(String[] seats) {
        for (String seat : seats) {
            if (taken.contains(seat)) {
                return "seat taken " + seat;
            }
            if (Integer.parseInt(seat.substring(1)) > rows || seat.charAt(0) - 'A' >= seatsPerRow) {
                return "no such seat " + seat;
            }
        }
        return null;
    }

    public void take(String[] seats) {
        taken.addAll(List.of(seats));
    }

    public void release(String[] seats) {
        List.of(seats).forEach(taken::remove);
    }

    List<String> freeSeats() {
        List<String> free = new ArrayList<>();
        for (int row = 1; row <= rows; row++) {
            for (int column = 0; column < seatsPerRow; column++) {
                String seat = "" + (char) ('A' + column) + row;
                if (!taken.contains(seat)) {
                    free.add(seat);
                }
            }
        }
        return free;
    }
}
