package pl.training.workshop.m8.s02_boy_scout;

import java.util.List;

/**
 * Zamówienie przekazane do magazynu. Pozycje są w kolejności, w jakiej leżą na trasie zbierania towaru.
 * {@code giftWrap} przychodzi z koszyka od dawna, ale wydruk go jeszcze nie pokazuje.
 */
public record PackingOrder(String orderId, String customerName, List<PackingItem> items, boolean giftWrap) {
}
