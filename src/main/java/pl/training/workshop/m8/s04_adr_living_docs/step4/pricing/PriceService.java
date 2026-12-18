package pl.training.workshop.m8.s04_adr_living_docs.step4.pricing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Cennik. Nie zna modułu powiadomień: ogłasza {@link PriceChanged} zarejestrowanym słuchaczom (ADR-0001). */
public class PriceService {
    private final Map<String, BigDecimal> prices = new HashMap<>();
    private final List<PriceListener> listeners = new ArrayList<>();

    public void addListener(PriceListener listener) {
        listeners.add(listener);
    }

    public void addProduct(String sku, BigDecimal price) {
        prices.put(sku, price);
    }

    public void changePrice(String sku, BigDecimal newPrice) {
        BigDecimal oldPrice = prices.put(sku, newPrice);
        if (oldPrice != null) {
            PriceChanged event = new PriceChanged(sku, oldPrice, newPrice);
            listeners.forEach(listener -> listener.priceChanged(event));
        }
    }

    public BigDecimal price(String sku) {
        return prices.get(sku);
    }
}
