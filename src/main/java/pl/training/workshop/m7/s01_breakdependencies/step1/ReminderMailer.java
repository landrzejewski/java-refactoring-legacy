package pl.training.workshop.m7.s01_breakdependencies.step1;

/**
 * Statyczny klient SMTP. Poza produkcją serwer jest nieosiągalny i send() rzuca wyjątek.
 *
 * Rola w scenie: trzecia ukryta zależność. Wywołanie statyczne nie jest seamem:
 * implementację wybiera miejsce wywołania, a test nie ma jak jej podmienić ani podejrzeć.
 */
public final class ReminderMailer {
    private ReminderMailer() {
    }

    public static void send(String to, String subject, String body) {
        throw new IllegalStateException("SMTP smtp.kino.pl niedostepny (" + to + ")");
    }
}
