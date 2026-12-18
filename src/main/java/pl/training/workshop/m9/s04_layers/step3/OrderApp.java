package pl.training.workshop.m9.s04_layers.step3;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;
import pl.training.workshop.m9.s04_layers.OrderApi;
import pl.training.workshop.m9.s04_layers.step3.orders.api.OrderController;
import pl.training.workshop.m9.s04_layers.step3.orders.application.PlaceOrderUseCase;
import pl.training.workshop.m9.s04_layers.step3.orders.infrastructure.InMemoryOrderRepository;
import pl.training.workshop.m9.s04_layers.step3.orders.infrastructure.InMemoryTransactions;

/** Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link OrderApi}. */
public final class OrderApp implements OrderApi {
    private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
    private final OrderController controller =
            new OrderController(new PlaceOrderUseCase(repository, new InMemoryTransactions()));

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderApp() {
    }

    @Override
    public HttpResponse post(Map<String, String> form) {
        return controller.handle(form);
    }

    @Override
    public List<String> storedOrders() {
        return repository.rows();
    }
}
