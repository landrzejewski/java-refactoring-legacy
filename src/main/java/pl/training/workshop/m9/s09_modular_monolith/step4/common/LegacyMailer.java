package pl.training.workshop.m9.s09_modular_monolith.step4.common;

import java.util.ArrayList;
import java.util.List;

/** Kopia starego serwera poczty wołanego statycznie (jak {@code legacy/LegacyMailer}). */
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
