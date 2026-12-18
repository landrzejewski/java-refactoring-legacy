package pl.training.workshop.m8.s04_adr_living_docs.step1.notification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m8.s04_adr_living_docs.MailOutbox;

/** Powiadomienia o obniżkach cen dla subskrybentów produktu. */
public class PriceDropMailer {
    /**
     * Stary temat wiadomości bez polskich znaków. Klienci B2B mają na nim filtry pocztowe, więc zostaje
     * do czasu przeniesienia ich na nowy szablon.
     */
    static final String LEGACY_SUBJECT = "Cena spadla: %s %s";

    private final MailOutbox outbox;
    private final Map<String, List<String>> subscribers = new LinkedHashMap<>();

    public PriceDropMailer(MailOutbox outbox) {
        this.outbox = outbox;
    }

    public void subscribe(String sku, String email) {
        subscribers.computeIfAbsent(sku, key -> new ArrayList<>()).add(email);
    }

    public void priceDropped(String sku, BigDecimal newPrice) {
        for (String email : subscribers.getOrDefault(sku, List.of())) {
            outbox.send(email, String.format(LEGACY_SUBJECT, sku, newPrice));
        }
    }
}
