package pl.training.workshop.m4.s11_encapsulatecollection.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m4.s11_encapsulatecollection.Seat;

/**
 * Start: rezerwacja z publiczną, mutowalną listą miejsc.
 *
 * <p>Co boli: {@code final} blokuje tylko przypisanie nowej listy, a nie zmianę zawartości. Każdy może
 * dodać, usunąć albo wyczyścić miejsca z pominięciem rezerwacji, więc Booking nie ma jak pilnować
 * reguł o miejscach (limit, brak duplikatów, blokada po opłaceniu) ani reagować na zmianę.
 *
 * <p>Na co patrzeć: kto zmienia listę (SeatDesk) i co dostaje ktoś, kto listę tylko czyta.
 * Zastanów się, czy czytelnik ma widzieć późniejsze zmiany, czy stan z chwili odczytu.
 */
public final class Booking {
    private static final BigDecimal PRICE_2D = new BigDecimal("25.00");
    private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");

    public final List<Seat> seats = new ArrayList<>();

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Seat seat : seats) {
            total = total.add(seat.row() >= 10 ? PRICE_2D.add(VIP_SURCHARGE) : PRICE_2D);
        }
        return total;
    }
}
