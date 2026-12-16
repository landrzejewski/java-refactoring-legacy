package pl.training.workshop.exercise.m3.infra;

import java.util.ArrayList;
import java.util.List;

/** Bramka SMS (symulowana). Numery zaczynające się od 000 są odrzucane. */
public final class SmsGateway {
    /** Wszystkie przyjęte wiadomości, w kolejności wysłania. */
    public static final List<String> SENT = new ArrayList<>();

    private final String host;
    private final int port;

    public SmsGateway(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String send(String command) {
        if (command.startsWith("AT+CMGS=\"+48000")) {
            return "+CMS ERROR: 21";
        }
        SENT.add(host + ":" + port + " " + command);
        return "+CMGS: " + SENT.size();
    }
}
