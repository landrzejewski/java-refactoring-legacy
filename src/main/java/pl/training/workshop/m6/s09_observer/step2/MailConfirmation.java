package pl.training.workshop.m6.s09_observer.step2;

import pl.training.workshop.m6.s09_observer.Mailer;

/** Krok 2: obserwator konkretny - potwierdzenie mailem. Przejął jedną linię z dawnego {@code notifyPaid}. */
public record MailConfirmation(Mailer mailer) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        mailer.send(event.email(),
                "Potwierdzenie platnosci " + event.reservationId() + ": " + event.amount());
    }
}
