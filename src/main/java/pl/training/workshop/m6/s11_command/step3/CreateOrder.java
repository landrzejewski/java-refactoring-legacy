package pl.training.workshop.m6.s11_command.step3;

import java.util.Map;

import pl.training.workshop.m6.s11_command.Orders;

/** Polecenie konkretne: utworzenie zamówienia. Odbiorca: {@link Orders}. */
final class CreateOrder implements Action {
    private final Orders orders;

    CreateOrder(Orders orders) {
        this.orders = orders;
    }

    @Override
    public String execute(Map<String, String> params) {
        String customer = params.get("customer");
        String sku = params.get("sku");
        if (customer == null || customer.isBlank()) {
            return "error: customer required";
        }
        if (sku == null || sku.isBlank()) {
            return "error: sku required";
        }
        int quantity = Integer.parseInt(params.getOrDefault("qty", "1"));
        if (quantity <= 0) {
            return "error: quantity must be positive";
        }
        String id = orders.create(customer.trim(), sku.trim(), quantity);
        return "created " + id;
    }
}
