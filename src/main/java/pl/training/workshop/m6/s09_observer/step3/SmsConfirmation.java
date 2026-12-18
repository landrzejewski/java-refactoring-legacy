package pl.training.workshop.m6.s09_observer.step3;

import pl.training.workshop.m6.s09_observer.SmsGateway;

/** Krok 3: bez zmian - obserwator konkretny - potwierdzenie SMS. Przejął jedną linię z dawnego {@code notifyPaid}. */
public record SmsConfirmation(SmsGateway sms) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        sms.send(event.phone(), "Oplacono " + event.reservationId());
    }
}
