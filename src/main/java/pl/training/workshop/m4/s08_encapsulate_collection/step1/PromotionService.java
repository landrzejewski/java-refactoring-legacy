package pl.training.workshop.m4.s08_encapsulate_collection.step1;

import java.math.BigDecimal;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;

/**
 * Start: promocja „kubek gratis od 200 zł” dopisuje pozycję prosto do listy zamówienia.
 * Wołana przy składaniu zamówienia, czyli zawsze przed wysyłką.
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
            order.lines().add(new OrderLine(GIFT_SKU, 1, BigDecimal.ZERO));
            order.recalculateTotal();
        }
    }
}
