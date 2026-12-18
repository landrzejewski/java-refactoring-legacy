package pl.training.workshop.m4.s11_basic_sequence;

/** Poczta. Kontrakt sceny - nie zmieniaj. */
public interface Mailer {
    void send(String to, String subject, String body);
}
