package pl.training.workshop.m9.s02_anemic_model.step5;

import java.math.BigDecimal;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/**
 * Koszyk w sklepie internetowym. Od kroku 2 reguły dodawania pozycji pilnuje {@link Order#addLine}.
 * Krok 1: {@code validateAndSave} („i” w nazwie - dwa zadania) rozdzielone na zapytanie {@link #isComplete}
 * i polecenie {@link #submit}.
 */
public class CheckoutService {
    private final OrderRepository repository;

    public CheckoutService(OrderRepository repository) {
        this.repository = repository;
    }

    public void addProduct(Order order, String sku, int quantity, BigDecimal unitPrice) {
        order.addLine(sku, quantity, unitPrice);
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
