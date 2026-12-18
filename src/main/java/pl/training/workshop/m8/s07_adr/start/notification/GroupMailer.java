package pl.training.workshop.m8.s07_adr.start.notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Start: powiadomienia o rabacie grupowym. Leży poza pakietem cennika, ale cennik je woła,
 * więc pakiet {@code pricing} zależy od {@code notification} - wbrew regule R1 z ADR-0007.
 */
public final class GroupMailer {
    private final List<String> sent = new ArrayList<>();

    public void groupDiscountGranted(String organizer, int tickets) {
        sent.add(organizer + ": rabat grupowy dla " + tickets + " biletow");
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
