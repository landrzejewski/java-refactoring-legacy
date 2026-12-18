package pl.training.workshop.m1.s04_smell_hunt;

import java.util.ArrayList;
import java.util.List;

/** Statyczna poczta, jak w ShopLegacy. Zamiast wysyłać, zapisuje wiadomości w {@link #OUTBOX}. */
public final class Mailer {
    public static final List<String> OUTBOX = new ArrayList<>();

    private Mailer() {
    }

    public static void send(String to, String text) {
        OUTBOX.add(to + ": " + text);
    }

    public static void reset() {
        OUTBOX.clear();
    }
}
