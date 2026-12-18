package pl.training.workshop.m3.s11_dip.step2;

import pl.training.workshop.m3.s11_dip.step2.app.ConfirmReservation;
import pl.training.workshop.m3.s11_dip.step2.infra.SmtpMailSender;

/**
 * Composition root wariantu: jedyne miejsce, które tworzy klienta SMTP i składa graf obiektów. W
 * kroku 2 bez zmian.
 */
public final class Main {
    private Main() {
    }

    public static ConfirmReservation confirmReservation() {
        return new ConfirmReservation(new SmtpMailSender("smtp.kino.pl", 25));
    }
}
