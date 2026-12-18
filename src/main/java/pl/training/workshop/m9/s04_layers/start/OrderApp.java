package pl.training.workshop.m9.s04_layers.start;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;
import pl.training.workshop.m9.s04_layers.OrderApi;
import pl.training.workshop.m9.s04_layers.start.orders.OrderController;
import pl.training.workshop.m9.s04_layers.start.orders.SqlOrderDao;

/** Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link OrderApi}. */
public final class OrderApp implements OrderApi {
    private final SqlOrderDao dao = new SqlOrderDao();
    private final OrderController controller = new OrderController(dao);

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
