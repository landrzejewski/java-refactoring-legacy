package pl.training.workshop.m9.s02_anemic_model.start;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s02_anemic_model.OrderDesk;
import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/** Składa usługi zamówień. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class OrderDeskApp implements OrderDesk {
    private final Map<String, Order> orders = new HashMap<>();
    private final OrderRepository repository = new OrderRepository();
    private final CheckoutService checkout = new CheckoutService(repository);
    private final AdminPanel admin = new AdminPanel();
    private final ImportService importer = new ImportService();
    private final OrderService orderService = new OrderService();
    private int sequence;

    @Override
    public String open(String customerId) {
        sequence++;
        String id = "O-" + sequence;
        orders.put(id, new Order(id, customerId));
        return id;
    }

    @Override
    public void addAtCheckout(String orderId, String sku, int quantity, BigDecimal unitPrice) {
        checkout.addProduct(find(orderId), sku, quantity, unitPrice);
    }

    @Override
    public void addInAdminPanel(String orderId, String sku, int quantity, BigDecimal unitPrice) {
        admin.addLine(find(orderId), sku, quantity, unitPrice);
    }

    @Override
    public void addFromImport(String orderId, String sku, int quantity, BigDecimal unitPrice) {
        importer.importLine(find(orderId), sku, quantity, unitPrice);
    }

    @Override
    public boolean canSubmit(String orderId) {
        // validateAndSave zapisuje, więc zapytanie musi powtórzyć jego warunki
        Order order = find(orderId);
        return order.getStatus() == OrderStatus.OPEN && !order.getLines().isEmpty();
    }

    @Override
    public void submit(String orderId) {
        if (!checkout.validateAndSave(find(orderId))) {
            throw new IllegalStateException("order " + orderId + " cannot be submitted");
        }
    }

    @Override
    public int submittedCount() {
        return repository.count();
    }

    @Override
    public void pay(String orderId) {
        orderService.pay(find(orderId));
    }

    @Override
    public void cancel(String orderId) {
        orderService.cancel(find(orderId));
    }

    @Override
    public OrderStatus status(String orderId) {
        return find(orderId).getStatus();
    }

    @Override
    public BigDecimal total(String orderId) {
        return find(orderId).getTotal();
    }

    @Override
    public int lineCount(String orderId) {
        return find(orderId).getLines().size();
    }

    @Override
    public List<?> exposedLines(String orderId) {
        return find(orderId).getLines();
    }

    private Order find(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return order;
    }
}
