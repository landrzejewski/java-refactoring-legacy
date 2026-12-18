package pl.training.workshop.m9.s06_modularmonolith.step4.repertoire;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Krok 4: wnętrze modułu repertuaru, widoczne tylko w pakiecie. Sam pilnuje, które miejsca istnieją i które
 * są zajęte. Na zewnątrz wychodzi tylko {@code ScreeningInfo}.
 */
final class Screening {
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

    ScreeningInfo info() {
        return new ScreeningInfo(title, format, start, vipFromRow);
    }

    /** Powód, dla którego nie można zająć miejsc, albo null, gdy wszystkie są dostępne. */
    String refusal(String[] seats) {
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

    void take(String[] seats) {
        taken.addAll(List.of(seats));
    }

    void release(String[] seats) {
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
