package pl.training.workshop.m7.s12_returnasap.step1;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s12_returnasap.Seat;

/**
 * Krok 1: guard clauses (Replace Nested Conditional with Guard Clauses).
 *
 * Co się zmieniło: w seatClass() przypadki kończące (brak miejsca, zajęte) zwracają od razu,
 * a zmienna result zniknęła. W firstFree() otaczający if dla null zamienił się w strażnika
 * na początku metody.
 *
 * Bez zmian: pętla z flagą found i wynik niesiony w result - to zostaje na krok 2.
 */
public final class SeatFinder {
    private int inspected;

    public String seatClass(Seat seat, int vipFromRow) {
        if (seat == null) {
            return "BRAK";
        }
        if (seat.taken()) {
            return "ZAJETE";
        }
        if (seat.row() >= vipFromRow) {
            return "VIP";
        }
        return "STANDARD";
    }

    public Optional<String> firstFree(List<Seat> seats, int minRow) {
        if (seats == null) {
            return Optional.empty();
        }
        String result = null;
        boolean found = false;
        int index = 0;
        while (!found && index < seats.size()) {
            Seat seat = seats.get(index);
            inspected++;
            if (seat.row() >= minRow && !seat.taken()) {
                result = seat.label();
                found = true;
            }
            index++;
        }
        return Optional.ofNullable(result);
    }

    public int inspected() {
        return inspected;
    }
}
