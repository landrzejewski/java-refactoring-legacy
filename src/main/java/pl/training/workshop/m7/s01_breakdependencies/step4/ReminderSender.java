package pl.training.workshop.m7.s01_breakdependencies.step4;

/**
 * Najwęższy seam dla powiadomień: interfejs funkcyjny z jedną metodą (krok 4).
 *
 * W teście wystarczy lambda, która zapisuje wiadomości do listy. W produkcji podstawiamy
 * referencję ReminderMailer::send, więc wysyłka działa dokładnie jak wcześniej.
 */
@FunctionalInterface
public interface ReminderSender {
    void send(String to, String subject, String body);
}
