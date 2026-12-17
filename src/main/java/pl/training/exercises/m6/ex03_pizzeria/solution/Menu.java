package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;
import java.util.Map;

/** Fabryka: jedyne miejsce, które wie, jakie pizze są w menu, jak się nazywają i ile kosztują. */
final class Menu {

    private record Item(String name, BigDecimal mediumPrice) {
    }

    private static final Map<String, Item> ITEMS = Map.of(
            "MARGHERITA", new Item("Margherita", new BigDecimal("29.00")),
            "DIAVOLA", new Item("Diavola", new BigDecimal("34.00")),
            "CAPRICCIOSA", new Item("Capricciosa", new BigDecimal("33.00")),
            "WEGETARIANSKA", new Item("Wegetarianska", new BigDecimal("31.50")));

    PizzaBuilder pizza(String menuItem, String size) {
        Item item = ITEMS.get(menuItem);
        if (item == null) {
            throw new IllegalArgumentException("Nie ma w menu: " + menuItem);
        }
        return new PizzaBuilder(new BasePizza(item.name(), Size.fromCode(size), item.mediumPrice()));
    }
}
