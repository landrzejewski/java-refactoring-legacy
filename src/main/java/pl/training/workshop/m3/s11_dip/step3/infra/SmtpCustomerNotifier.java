package pl.training.workshop.m3.s11_dip.step3.infra;

import pl.training.workshop.m3.s11_dip.step3.app.CustomerNotifier;

/**
 * Krok 3: adapter. Implementuje port polityki, więc to on importuje {@code app} (zależność
 * {@code infra -> app}). Tłumaczy potrzebę na protokół: składa MIME, wysyła przez
 * {@link SmtpMailSender} i zamienia kod SMTP inny niż 250 na błąd kontraktu.
 * <p>Ciało {@code notifyCustomer} przeniesione bez zmian z prywatnej metody {@code ConfirmReservation}
 * z kroku 2 (Move Method).
 */
public final class SmtpCustomerNotifier implements CustomerNotifier {
    private final SmtpMailSender mail;

    public SmtpCustomerNotifier(SmtpMailSender mail) {
        this.mail = mail;
    }

    @Override
    public void notifyCustomer(String email, String message) {
        String mime = "To: " + email + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
        String reply = mail.send(email, mime);
        if (!reply.startsWith("250")) {
            throw new IllegalStateException("SMTP odrzucil: " + reply);
        }
    }
}
