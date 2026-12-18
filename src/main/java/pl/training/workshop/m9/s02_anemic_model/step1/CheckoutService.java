package pl.training.workshop.m9.s02_anemic_model.step1;

import java.math.BigDecimal;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/**
 * Koszyk w sklepie internetowym: jedyne wejście, które pilnuje wszystkich reguł dodawania pozycji.
 * Krok 1: {@code validateAndSave} („i” w nazwie - dwa zadania) rozdzielone na zapytanie {@link #isComplete}
 * i polecenie {@link #submit}.
 */
public class CheckoutService {
    private final OrderRepository repository;

    public CheckoutService(OrderRepository repository) {
        this.repository = repository;
    }

    public void addProduct(Order order, String sku, int quantity, BigDecimal unitPrice) {
        if (order.getStatus() != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + order.getId() + " is not open");
        }
        if (order.getLines().size() >= 20) {
            throw new IllegalStateException("order " + order.getId() + " cannot have more than 20 lines");
        }
        order.getLines().add(new OrderLine(sku, quantity, unitPrice));
        order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));
    }

    /** Zapytanie: czy zamówienie można złożyć. Bez skutków ubocznych (Command-Query Separation). */
    public boolean isComplete(Order order) {
        return order.getStatus() == OrderStatus.OPEN && !order.getLines().isEmpty();
    }

    /** Polecenie: składa zamówienie. Niekompletne odrzuca wyjątkiem, zamiast zwracać {@code false}. */
    public void submit(Order order) {
        if (!isComplete(order)) {
            throw new IllegalStateException("order " + order.getId() + " cannot be submitted");
        }
        repository.save(order);
    }
}
