package pl.training.workshop.m4.s11_encapsulatecollection.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pl.training.workshop.m4.s11_encapsulatecollection.Seat;

/**
 * Krok 2 (zmiana kontraktu gettera): seats() zwraca niemodyfikowalny WIDOK
 * ({@code Collections.unmodifiableList}).
 *
 * <p>Co się zmieniło: klient nie zmieni już członkostwa listy (UnsupportedOperationException),
 * ale nadal widzi późniejsze zmiany właściciela, bo widok patrzy na tę samą listę.
 * Ten krok jest bezpieczny dopiero wtedy, gdy żaden klient nie modyfikuje listy przez getter:
 * taki kod nadal się kompiluje, a błąd wychodzi dopiero w działaniu. Dlatego krok 1 był pierwszy.
 *
 * <p>Bez zmian: wynik operacji kasy. Koszt: kto przegląda widok w pętli, gdy właściciel zmienia
 * listę, dostanie ConcurrentModificationException.
 */
public final class Booking {
    private static final BigDecimal PRICE_2D = new BigDecimal("25.00");
    private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");

    private final List<Seat> seats = new ArrayList<>();

    /** Żywy widok tylko do odczytu. */
    public List<Seat> seats() {
        return Collections.unmodifiableList(seats);
    }

    public void addSeat(Seat seat) {
        seats.add(seat);
    }

    public void removeSeat(Seat seat) {
        seats.remove(seat);
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Seat seat : seats) {
            total = total.add(seat.row() >= 10 ? PRICE_2D.add(VIP_SURCHARGE) : PRICE_2D);
        }
        return total;
    }
}
