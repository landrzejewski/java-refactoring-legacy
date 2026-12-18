package pl.training.workshop.legacy;

import java.util.ArrayList;
import java.util.List;

/**
 * "Serwer SMTP" starego systemu - statyczna skrzynka nadawcza.
 *
 * <p>Statyczne metody nie mają szwu: kodu, który z nich korzysta, nie da się przetestować z innym
 * nadawcą. Tutaj pomaga tylko to, że skrzynka {@link #SENT} jest publiczna, więc golden master
 * może ją odczytać. W prawdziwym systemie byłby to wywołany na żywo serwer poczty (m7/s01, m7/s15).
 */
public final class LegacyMailer {
    public static final List<String> SENT = new ArrayList<>();

    private LegacyMailer() {
    }

    public static void send(String to, String subject, String body) {
        SENT.add("MAIL to=" + to + " subject=" + subject + " body=" + body);
    }

    public static void sms(String phone, String text) {
        SENT.add("SMS to=" + phone + " text=" + text);
    }
}
