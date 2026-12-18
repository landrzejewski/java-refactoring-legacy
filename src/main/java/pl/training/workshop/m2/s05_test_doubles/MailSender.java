package pl.training.workshop.m2.s05_test_doubles;

/** Serwer poczty - zależność NIEZARZĄDZANA: skutek (mail u klienta) widzą inni. Nie zmieniaj. */
public interface MailSender {
    void send(String to, String subject, String body);
}
