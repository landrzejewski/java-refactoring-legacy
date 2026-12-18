package pl.training.workshop.m7.s15_behaviourvector.step2;

/**
 * Statyczny klient SMTP. Z testu nie widać, co i do kogo wysłał.
 *
 * Rola w scenie: maile to efekt uboczny, w którym ukryła się regresja. Klasa jest taka sama
 * w start i każdym kroku; od kroku 1 produkcja podstawia CinemaMailer::send jako Mailer.
 */
public final class CinemaMailer {
    private CinemaMailer() {
    }

    public static void send(String to, String text) {
        // produkcyjnie: SMTP smtp.kino.pl
    }
}
