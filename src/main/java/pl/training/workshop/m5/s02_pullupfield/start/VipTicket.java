package pl.training.workshop.m5.s02_pullupfield.start;

import java.util.Locale;

/**
 * Stan wyjściowy sceny s02: bilet VIP.
 *
 * Konstruktor zamienia miejsce na wielkie litery. Ta reguła dotyczy tylko biletu VIP i nie wolno
 * jej zgubić ani przypadkiem rozciągnąć na inne bilety.
 */
public final class VipTicket extends Ticket {
    private final String seat;

    public VipTicket(String seat) {
        // reguła tylko dla VIP: "k12" staje się "K12"
        this.seat = seat.toUpperCase(Locale.ROOT);
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "VIP " + seat;
    }
}
