package pl.training.workshop.m8.s04_adr_living_docs.step1.pricing;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m8.s04_adr_living_docs.step1.notification.PriceDropMailer;

/**
 * Cennik. Woła wprost moduł powiadomień: każda zmiana w sposobie powiadamiania (nowy kanał, kolejka, inny
 * zespół) wymaga zmiany cennika, a testy cennika potrzebują poczty.
 */
public class PriceService {
    private final Map<String, BigDecimal> prices = new HashMap<>();
    private final PriceDropMailer mailer;

    public PriceService(PriceDropMailer mailer) {
        this.mailer = mailer;
    }

    public void addProduct(String sku, BigDecimal price) {
        prices.put(sku, price);
    }

    public void changePrice(String sku, BigDecimal newPrice) {
        BigDecimal oldPrice = prices.put(sku, newPrice);
        if (oldPrice != null && newPrice.compareTo(oldPrice) < 0) {
            mailer.priceDropped(sku, newPrice);
        }
    }

    public BigDecimal price(String sku) {
        return prices.get(sku);
    }
}
