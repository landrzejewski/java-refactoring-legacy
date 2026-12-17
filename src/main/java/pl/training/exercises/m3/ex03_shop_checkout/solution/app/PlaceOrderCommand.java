package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

import java.util.List;

/** Dane wejściowe przypadku użycia: proste rekordy zamiast mapy parametrów HTTP. */
public record PlaceOrderCommand(String email, List<Item> items) {

    public record Item(String sku, int quantity) {
    }

    public PlaceOrderCommand {
        items = List.copyOf(items);
    }
}
