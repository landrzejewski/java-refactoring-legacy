package pl.training.workshop.m8.s04_shadowlimits.step2;

import java.math.BigDecimal;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;
import pl.training.workshop.m8.s04_shadowlimits.Infrastructure;
import pl.training.workshop.shared.Money;

/**
 * Krok 2 (bez zmian): stara ścieżka rezerwacji - autorytatywna, wykonuje prawdziwe efekty.
 * Cień wycina z dziennika infrastruktury wpisy dodane przez tę klasę i porównuje je z zamiarami kandydata.
 */
public final class LegacyBookingFlow {
    private final Infrastructure infra;

    public LegacyBookingFlow(Infrastructure infra) {
        this.infra = infra;
    }

    public String book(BookingRequest r) {
        double total = 25.00 * r.tickets() + 2.00 * r.tickets();
        Money amount = new Money(BigDecimal.valueOf(total));
        infra.charge(r.card(), amount);
        infra.save(r.title() + ";" + r.email() + ";" + r.tickets() + ";" + amount);
        infra.sendMail(r.email(), "Bilety " + r.title() + " x" + r.tickets() + ", zaplacono " + amount);
        return "OK " + amount;
    }
}
