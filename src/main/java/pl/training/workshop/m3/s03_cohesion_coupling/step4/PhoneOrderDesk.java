package pl.training.workshop.m3.s03_cohesion_coupling.step4;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Zamówienia telefoniczne: ta sama reguła wyboru magazynu co online, bo jest zapisana raz - w selektorze. */
class PhoneOrderDesk {
    private final Inventory inventory;
    private final WarehouseSelector selector;

    PhoneOrderDesk(Inventory inventory, WarehouseSelector selector) {
        this.inventory = inventory;
        this.selector = selector;
    }

    String place(Order order) {
        String chosen = selector.choose(order);
        inventory.warehouse(chosen).item(order.sku()).reserve(order.quantity());

        PriceQuote quote = PriceQuote.of(order.loyalCustomer(), order.quantity(), order.unitPrice());
        return order.id() + ": " + chosen + " " + order.quantity() + " x " + order.sku() + " = " + quote.total();
    }
}
