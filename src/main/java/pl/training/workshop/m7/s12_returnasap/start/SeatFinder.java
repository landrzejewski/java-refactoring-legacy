package pl.training.workshop.m7.s12_returnasap.start;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s12_returnasap.Seat;

/**
 * Start: dwie metody napisane w stylu "jeden punkt wyjścia".
 *
 * Co jest nie tak: seatClass() niesie wynik w zmiennej result przez trzy poziomy if-ów,
 * a firstFree() szuka w pętli while z flagą found, która łączy dwie informacje: czy są
 * jeszcze miejsca i czy już coś znaleziono. Żeby ustalić wynik, trzeba prześledzić każde
 * przypisanie aż do końca metody.
 *
 * Pułapka: licznik inspected (metryka dla działu IT) zwiększa się dla każdego sprawdzonego
 * miejsca, także tego, które okazało się wynikiem. To efekt uboczny, który musi przetrwać
 * każdą zmianę. Druga, mniej widoczna: wynik jest opakowany przez Optional.ofNullable,
 * więc miejsce bez etykiety daje pusty wynik, a nie wyjątek.
 */
public final class SeatFinder {
    private int inspected;

    public String seatClass(Seat seat, int vipFromRow) {
        String result = "STANDARD";
        if (seat != null) {
            if (!seat.taken()) {
                if (seat.row() >= vipFromRow) {
                    result = "VIP";
                }
            } else {
                result = "ZAJETE";
            }
        } else {
            result = "BRAK";
        }
        return result;
    }

    public Optional<String> firstFree(List<Seat> seats, int minRow) {
        String result = null;
        if (seats != null) {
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
        }
        return Optional.ofNullable(result);
    }

    public int inspected() {
        return inspected;
    }
}
