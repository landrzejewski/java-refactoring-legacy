package pl.training.workshop.m4.s08_encapsulate_collection.step4;

import java.math.BigDecimal;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;

/**
 * Krok 2: promocja dodaje gratis przez {@code addLine}. Sprawdzone przed zmianą (⌥F7): promocję woła się
 * tylko przed wysyłką, więc blokada w {@code addLine} nie zmienia jej zachowania.
 */
public class PromotionService {
    static final String GIFT_SKU = "GRATIS-KUBEK";
    private static final BigDecimal GIFT_THRESHOLD = new BigDecimal("200.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PromotionService() {
    }

    public void addFreeGift(Order order) {
        boolean hasGift = order.lines().stream().anyMatch(line -> line.sku().equals(GIFT_SKU));
        if (order.total().compareTo(GIFT_THRESHOLD) >= 0 && !hasGift) {
            order.addLine(new OrderLine(GIFT_SKU, 1, BigDecimal.ZERO));
        }
    }
}
