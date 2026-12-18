package pl.training.workshop.m9.s04_layers.step2;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;
import pl.training.workshop.m9.s04_layers.OrderApi;
import pl.training.workshop.m9.s04_layers.step2.orders.api.OrderController;
import pl.training.workshop.m9.s04_layers.step2.orders.application.PlaceOrderUseCase;
import pl.training.workshop.m9.s04_layers.step2.orders.infrastructure.InMemoryTransactions;
import pl.training.workshop.m9.s04_layers.step2.orders.infrastructure.SqlOrderDao;

/** Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link OrderApi}. */
public final class OrderApp implements OrderApi {
    private final SqlOrderDao dao = new SqlOrderDao();
    private final OrderController controller =
            new OrderController(new PlaceOrderUseCase(dao, new InMemoryTransactions()));

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderApp() {
    }

    @Override
    public HttpResponse post(Map<String, String> form) {
        return controller.handle(form);
    }

    @Override
    public List<String> storedOrders() {
        return dao.rows();
    }
}
