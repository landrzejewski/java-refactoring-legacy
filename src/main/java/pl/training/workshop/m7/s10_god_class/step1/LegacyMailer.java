package pl.training.workshop.m7.s10_god_class.step1;

import java.util.ArrayList;
import java.util.List;

/**
 * Stary serwer poczty wołany statycznie z każdego miejsca systemu. Wywołanie statyczne nie jest szwem
 * (slajd 2.8): kodu, który go używa, nie da się przetestować bez wysyłania „prawdziwej” poczty. Tutaj poczta
 * trafia do statycznej skrzynki {@link #SENT}, żeby test golden master mógł ją przeczytać.
 */
public final class LegacyMailer {
    public static final List<String> SENT = new ArrayList<>();

    private LegacyMailer() {
    }

    public static void send(String to, String subject, String body) {
        SENT.add("to=" + to + " | " + subject + " | " + body);
    }

    public static void reset() {
        SENT.clear();
    }
}
