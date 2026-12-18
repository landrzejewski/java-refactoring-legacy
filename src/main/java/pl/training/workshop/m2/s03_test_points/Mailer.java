package pl.training.workshop.m2.s03_test_points;

/** Serwer poczty. Nie zmieniaj. */
public interface Mailer {
    void send(String to, String subject, String body);
}
