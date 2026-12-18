package pl.training.workshop.m9.s06_modularmonolith.step1.notifications;

import java.util.ArrayList;
import java.util.List;

/** Krok 1: „serwer SMTP” przeniesiony do modułu powiadomień, bo tylko on wysyła wiadomości. */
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
