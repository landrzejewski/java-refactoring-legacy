package pl.training.workshop.m9.s04_layers.step4;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.CsvImport;
import pl.training.workshop.m9.s04_layers.HttpResponse;
import pl.training.workshop.m9.s04_layers.OrderApi;
import pl.training.workshop.m9.s04_layers.step4.orders.api.CsvOrderImport;
import pl.training.workshop.m9.s04_layers.step4.orders.api.OrderController;
import pl.training.workshop.m9.s04_layers.step4.orders.application.PlaceOrderUseCase;
import pl.training.workshop.m9.s04_layers.step4.orders.infrastructure.InMemoryOrderRepository;
import pl.training.workshop.m9.s04_layers.step4.orders.infrastructure.InMemoryTransactions;

/**
 * Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link OrderApi}.
 * Krok 4: oba kanały (HTTP i CSV) dostają ten sam przypadek użycia.
 */
public final class OrderApp implements OrderApi, CsvImport {
    private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
    private final PlaceOrderUseCase placeOrder = new PlaceOrderUseCase(repository, new InMemoryTransactions());
    private final OrderController controller = new OrderController(placeOrder);
    private final CsvOrderImport csvImport = new CsvOrderImport(placeOrder);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderApp() {
    }

    @Override
    public HttpResponse post(Map<String, String> form) {
        return controller.handle(form);
    }

    @Override
    public List<String> importCsv(String csv) {
        return csvImport.importCsv(csv);
    }

    @Override
    public List<String> storedOrders() {
        return repository.rows();
    }
}
