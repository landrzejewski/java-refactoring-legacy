package pl.training.workshop.m5.s02_pullupfield.step3;

import java.util.Locale;

/**
 * Krok 3 sceny s02: normalizacja VIP zostaje w podklasie.
 *
 * Podklasa przekazuje bazie gotową, znormalizowaną wartość. Baza nie wie nic o wielkich literach.
 */
public final class VipTicket extends Ticket {
    public VipTicket(String seat) {
        // reguła VIP przed przekazaniem do bazy; baza dostaje już gotową wartość
        super(seat.toUpperCase(Locale.ROOT));
    }

    @Override
    public String describe() {
        return "VIP " + seat();
    }
}
