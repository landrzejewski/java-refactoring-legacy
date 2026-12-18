package pl.training.workshop.m6.s09_observer.start;

import pl.training.workshop.m6.s09_observer.LoyaltyProgram;
import pl.training.workshop.m6.s09_observer.Mailer;
import pl.training.workshop.m6.s09_observer.SmsGateway;

/**
 * Start: korzeń kompozycji aplikacji - jedyne miejsce, w którym powstaje serwis płatności.
 *
 * <p>Test woła tylko {@link #standard}, więc sygnatura tej metody jest stałym punktem wejścia.
 * Dziś przekazuje porty do konstruktora serwisu, który sam decyduje, kogo i w jakiej
 * kolejności powiadomić.
 */
public final class PaymentServices {
    private PaymentServices() {
    }

    public static PaymentService standard(Mailer mailer, SmsGateway sms, LoyaltyProgram loyalty) {
        return new PaymentService(mailer, sms, loyalty);
    }
}
