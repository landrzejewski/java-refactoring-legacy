package pl.training.exercises.m7.ex03_clinic;

import java.util.ArrayList;
import java.util.List;

/**
 * Bramka SMS operatora (symulowana) - część kontraktu ćwiczenia, traktuj ją jak bibliotekę dostawcy: nie zmieniaj jej.
 * W produkcji wysyła wiadomość przez sieć. Przyjmuje tylko numery w formacie +48 i dziewięć cyfr.
 */
public final class SmsGateway {

    /** Wszystkie wysłane wiadomości w kolejności wysłania: "numer tekst". Testy czyszczą tę listę przed każdym testem. */
    public static final List<String> SENT = new ArrayList<>();

    private SmsGateway() {
    }

    public static void send(String phone, String text) {
        if (!phone.matches("\\+48\\d{9}")) {
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        }
        SENT.add(phone + " " + text);
    }
}
