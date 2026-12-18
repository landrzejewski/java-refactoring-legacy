package pl.training.workshop.m6.s09_observer.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s09_observer.LoyaltyProgram;
import pl.training.workshop.m6.s09_observer.Mailer;
import pl.training.workshop.m6.s09_observer.Payment;
import pl.training.workshop.m6.s09_observer.SmsGateway;

/**
 * Krok 1: obiekt zdarzenia i Extract Method {@code notifyPaid}.
 *
 * <p>Co się zmieniło: trzy powiadomienia wydzielono do {@link #notifyPaid(ReservationPaid)},
 * a dane czytają one ze zdarzenia, nie z {@link Payment}. {@code confirm} najpierw zapisuje
 * opłatę, potem tworzy zdarzenie i powiadamia.
 *
 * <p>Co bez zmian: odbiorcy, kolejność, fail-fast. Nic nie jest jeszcze dynamiczne - to
 * przygotowanie, żeby każdy odbiorca dostawał ten sam obiekt zdarzenia.
 */
public final class PaymentService {
    private final Mailer mailer;
    private final SmsGateway sms;
    private final LoyaltyProgram loyalty;
    private final List<String> paid = new ArrayList<>();

    public PaymentService(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
        this.mailer = mailer;
        this.sms = sms;
        this.loyalty = loyalty;
    }

    public void confirm(Payment payment) {
        if (payment.amount().amount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        paid.add(payment.reservationId());
        notifyPaid(new ReservationPaid(
                payment.reservationId(), payment.email(), payment.phone(), payment.amount()));
    }

    // Jedno miejsce powiadamiania - w kroku 2 zamieni się w pętlę po obserwatorach.
    private void notifyPaid(ReservationPaid event) {
        mailer.send(event.email(),
                "Potwierdzenie platnosci " + event.reservationId() + ": " + event.amount());
        sms.send(event.phone(), "Oplacono " + event.reservationId());
        loyalty.addPoints(event.email(), event.amount().amount().intValue() / 10);
    }

    public List<String> paid() {
        return List.copyOf(paid);
    }
}
