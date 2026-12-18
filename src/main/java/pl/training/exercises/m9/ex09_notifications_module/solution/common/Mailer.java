package pl.training.exercises.m9.ex09_notifications_module.solution.common;

import java.util.ArrayList;
import java.util.List;

/** Bramka e-mail i SMS wołana statycznie. Wysłane wiadomości trafiają do {@link #SENT}. */
public final class Mailer {
    public static final List<String> SENT = new ArrayList<>();

    private Mailer() {
    }

    public static void email(String to, String subject) {
        SENT.add("email " + to + " | " + subject);
    }

    public static void sms(String phone, String text) {
        SENT.add("sms " + phone + " | " + text);
    }

    public static void reset() {
        SENT.clear();
    }
}
