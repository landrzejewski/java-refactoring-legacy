package pl.training.workshop.m6.s09_observer.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s09_observer.LoyaltyProgram;
import pl.training.workshop.m6.s09_observer.Mailer;
import pl.training.workshop.m6.s09_observer.Payment;
import pl.training.workshop.m6.s09_observer.SmsGateway;

/**
 * Start: po opłaceniu serwis na sztywno woła pocztę, SMS i program lojalnościowy.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>serwis płatności zależy od trzech integracji, choć żadna nie należy do jego
 *       odpowiedzialności;</li>
 *   <li>każdy nowy odbiorca (np. powiadomienie push) to zmiana tej klasy i jej konstruktora;</li>
 *   <li>test {@link #confirm} musi dostarczyć atrapy wszystkich trzech integracji.</li>
 * </ul>
 *
 * <p>Semantyka, którą każda zmiana musi zachować: kolejność mail - SMS - punkty, wszystko
 * synchronicznie, i fail-fast: wyjątek w SMS przerywa, punkty nie zostaną naliczone, a opłata
 * jest już zapisana w {@code paid}. Czy to dobra polityka, to osobne pytanie biznesowe.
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
        paid.add(payment.reservationId()); // opłata zapisana przed powiadomieniami
        // Trzech odbiorców wpisanych na sztywno; wyjątek w jednym przerywa następnych.
        mailer.send(payment.email(),
                "Potwierdzenie platnosci " + payment.reservationId() + ": " + payment.amount());
        sms.send(payment.phone(), "Oplacono " + payment.reservationId());
        loyalty.addPoints(payment.email(), payment.amount().amount().intValue() / 10);
    }

    public List<String> paid() {
        return List.copyOf(paid);
    }
}
