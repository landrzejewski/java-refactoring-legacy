package pl.training.exercises.m3.ex03_shop_checkout;

import java.util.ArrayList;
import java.util.List;

/** Imitacja klienta SMTP - część kontraktu, traktuj ją jak bibliotekę zewnętrzną i nie zmieniaj jej. */
public final class MailServer {

    public record Mail(String from, String to, String subject, String body) {
    }

    private final List<Mail> sent = new ArrayList<>();

    public void send(String from, String to, String subject, String body) {
        sent.add(new Mail(from, to, subject, body));
    }

    public List<Mail> sent() {
        return List.copyOf(sent);
    }
}
