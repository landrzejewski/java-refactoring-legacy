package pl.training.workshop.m3.s04_clean_architecture.step4;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.OrderEndpoint;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;
import pl.training.workshop.m3.s04_clean_architecture.step4.adapter.JdbcOrderRepository;
import pl.training.workshop.m3.s04_clean_architecture.step4.adapter.OrderController;
import pl.training.workshop.m3.s04_clean_architecture.step4.adapter.SmtpCustomerNotifier;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.PlaceOrder;

/**
 * Korzeń kompozycji (Seemann): jedyne miejsce, które zna konkretne klasy wszystkich kręgów. Leży poza
 * rdzeniem i poza adapterami. Punkt wejścia używany przez testy - nie zmieniaj sygnatury {@code compose}.
 */
public final class ShopApplication {

    private ShopApplication() {
    }

    public static OrderEndpoint compose(Jdbc jdbc, Smtp smtp) {
        PlaceOrder placeOrder = new PlaceOrder(new JdbcOrderRepository(jdbc), new SmtpCustomerNotifier(smtp));
        return new OrderController(placeOrder);
    }
}
