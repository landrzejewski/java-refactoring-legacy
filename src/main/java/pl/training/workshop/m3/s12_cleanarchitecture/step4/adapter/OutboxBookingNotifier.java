package pl.training.workshop.m3.s12_cleanarchitecture.step4.adapter;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.step4.app.BookingNotifier;
import pl.training.workshop.m3.s12_cleanarchitecture.step4.app.NewReservation;

/**
 * Adapter wyjściowy portu {@link BookingNotifier}: zna temat ("reservation-created") i format
 * treści komunikatu w {@code Outbox}.
 * <p>Powstał w kroku 2. Do końca sceny zmienia się tylko jego pakiet i importy.
 */
public final class OutboxBookingNotifier implements BookingNotifier {
    private final Outbox outbox;

    public OutboxBookingNotifier(Outbox outbox) {
        this.outbox = outbox;
    }

    @Override
    public void reservationCreated(String id, NewReservation reservation) {
        outbox.publish("reservation-created", id + ";" + reservation.email() + ";" + reservation.total());
    }
}
