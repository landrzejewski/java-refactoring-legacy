package pl.training.workshop.m8.s04_adr_living_docs.step2;

import java.math.BigDecimal;

import pl.training.workshop.m8.s04_adr_living_docs.MailOutbox;
import pl.training.workshop.m8.s04_adr_living_docs.PriceAdmin;
import pl.training.workshop.m8.s04_adr_living_docs.step2.notification.PriceDropMailer;
import pl.training.workshop.m8.s04_adr_living_docs.step2.pricing.PriceService;

/** Składanie aplikacji (korzeń wariantu, poza modułami): fasada nad cennikiem i powiadomieniami. */
public final class PriceAlertsApp implements PriceAdmin {
    private final PriceService prices;
    private final PriceDropMailer mailer;

    private PriceAlertsApp(PriceService prices, PriceDropMailer mailer) {
        this.prices = prices;
        this.mailer = mailer;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static PriceAdmin create(MailOutbox outbox) {
        PriceDropMailer mailer = new PriceDropMailer(outbox);
        PriceService prices = new PriceService();
        wireListenersSynchronously(prices, mailer);
        return new PriceAlertsApp(prices, mailer);
    }

    /**
     * Słuchacze wywoływani synchronicznie, w wątku zmiany ceny. Rozwiązanie przejściowe do czasu kolejki
     * zdarzeń (ADR-0001, „Konsekwencje”).
     */
    private static void wireListenersSynchronously(PriceService prices, PriceDropMailer mailer) {
        prices.addListener(mailer);
    }

    @Override
    public void addProduct(String sku, BigDecimal price) {
        prices.addProduct(sku, price);
    }

    @Override
    public void subscribe(String sku, String email) {
        mailer.subscribe(sku, email);
    }

    @Override
    public void changePrice(String sku, BigDecimal newPrice) {
        prices.changePrice(sku, newPrice);
    }

    @Override
    public BigDecimal price(String sku) {
        return prices.price(sku);
    }
}
