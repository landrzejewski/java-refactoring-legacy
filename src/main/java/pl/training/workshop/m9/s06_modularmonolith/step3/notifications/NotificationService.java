package pl.training.workshop.m9.s06_modularmonolith.step3.notifications;

import pl.training.workshop.m9.s06_modularmonolith.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingCancelled;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingCreated;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingExpired;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.PaymentDeclined;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.TicketsPaid;
import pl.training.workshop.m9.s06_modularmonolith.step3.shared.Formats;

/**
 * Krok 3: zamienia zdarzenia sprzedaży na maile i SMS-y. {@code switch} po zapieczętowanym typie nie ma
 * gałęzi {@code default}, więc nowe zdarzenie bez obsługi nie skompiluje się.
 *
 * <p>Zależność od {@code Loyalty} jest uczciwa: treść maila zawiera liczbę punktów, a regułę ich liczenia zna tylko
 * program lojalnościowy.
 */
public final class NotificationService {
    private final Loyalty loyalty;

    public NotificationService(Loyalty loyalty) {
        this.loyalty = loyalty;
    }

    public void on(SalesEvent event) {
        switch (event) {
            case BookingCreated created -> LegacyMailer.send(created.email(), "Rezerwacja " + created.bookingId(),
                    "Film: " + created.title() + ", miejsca: " + String.join(",", created.seats())
                            + ", do zaplaty: " + Formats.amount(created.total()));
            case PaymentDeclined declined -> LegacyMailer.send(declined.email(), "Platnosc odrzucona",
                    "Rezerwacja " + declined.bookingId());
            case TicketsPaid paid -> ticketsPaid(paid);
            case BookingExpired expired -> LegacyMailer.send(expired.email(), "Rezerwacja wygasla",
                    expired.bookingId());
            case BookingCancelled cancelled -> LegacyMailer.send(cancelled.email(),
                    "Anulowano " + cancelled.bookingId(), "Zwrot: " + Formats.amount(cancelled.refund()));
        }
    }

    private void ticketsPaid(TicketsPaid paid) {
        LegacyMailer.send(paid.email(), "Bilety " + paid.bookingId(), "Oplacono " + Formats.amount(paid.total())
                + ", punkty: +" + loyalty.pointsFor(paid.ticketsSum()));
        if (paid.phone() != null) {
            LegacyMailer.sms(paid.phone(), "CineLegacy: bilety " + paid.bookingId() + " oplacone");
        }
    }
}
