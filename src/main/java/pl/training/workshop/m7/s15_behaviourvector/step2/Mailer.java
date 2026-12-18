package pl.training.workshop.m7.s15_behaviourvector.step2;

/**
 * Seam dla efektu ubocznego "wysłany mail" (krok 1). W teście lambda zapisuje wiadomości
 * do dziennika, w produkcji stoi CinemaMailer::send.
 */
@FunctionalInterface
public interface Mailer {
    void send(String to, String text);
}
