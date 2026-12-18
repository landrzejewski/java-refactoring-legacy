package pl.training.workshop.m7.s12_returnasap.step2;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s12_returnasap.Seat;

/**
 * Krok 2 (rozwiązanie): Return ASAP w pętli.
 *
 * Co się zmieniło: firstFree() zwraca wynik w miejscu, w którym jest ostateczny. Zniknęły
 * flaga found i zmienna result, a pętla while stała się zwykłą pętlą for z indeksem.
 *
 * Bez zmian: licznik inspected (inkrementacja stoi PRZED return), sposób czytania listy
 * (size() i get(index); iterator albo strumień to osobna zmiana) i wynik dla miejsca
 * bez etykiety (ofNullable, jak w start). seatClass() jak w kroku 1.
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
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            inspected++; // przed return: sprawdzone miejsce liczy się także wtedy, gdy jest wynikiem
            if (seat.row() >= minRow && !seat.taken()) {
                return Optional.ofNullable(seat.label()); // ofNullable, nie of: start dawał pusty wynik dla null
            }
        }
        return Optional.empty();
    }

    public int inspected() {
        return inspected;
    }
}
