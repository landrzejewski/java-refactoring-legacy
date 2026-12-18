package pl.training.workshop.m8.s04_adr_living_docs.step3.notification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m8.s04_adr_living_docs.MailOutbox;
import pl.training.workshop.m8.s04_adr_living_docs.step3.pricing.PriceChanged;
import pl.training.workshop.m8.s04_adr_living_docs.step3.pricing.PriceListener;

/** Powiadomienia o obniżkach cen dla subskrybentów produktu. Słucha cennika i sam decyduje, co jest obniżką. */
public class PriceDropMailer implements PriceListener {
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

    @Override
    public void priceChanged(PriceChanged event) {
        if (event.newPrice().compareTo(event.oldPrice()) < 0) {
            priceDropped(event.sku(), event.newPrice());
        }
    }

    private void priceDropped(String sku, BigDecimal newPrice) {
        for (String email : subscribers.getOrDefault(sku, List.of())) {
            outbox.send(email, String.format(LEGACY_SUBJECT, sku, newPrice));
        }
    }
}
