package pl.training.workshop.m3.s04_clean_architecture.step1;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.OrderEndpoint;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;
import pl.training.workshop.m3.s04_clean_architecture.step1.web.OrderController;

/** Start aplikacji. Punkt wejścia używany przez testy - nie zmieniaj sygnatury {@code compose}. */
public final class ShopApplication {

    private ShopApplication() {
    }

    public static OrderEndpoint compose(Jdbc jdbc, Smtp smtp) {
        return new OrderController(jdbc, smtp);
    }
}
