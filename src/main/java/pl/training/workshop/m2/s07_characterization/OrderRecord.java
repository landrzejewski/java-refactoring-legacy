package pl.training.workshop.m2.s07_characterization;

import java.util.List;

/** Zamówienie z dnia, wejście raportu. Nie zmieniaj. */
public record OrderRecord(String id, String customer, List<Item> items) {
}
