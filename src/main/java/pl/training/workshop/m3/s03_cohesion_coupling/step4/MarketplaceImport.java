package pl.training.workshop.m3.s03_cohesion_coupling.step4;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/**
 * Import z marketplace: zawsze magazyn centralny. Od kroku 1 przez {@code reserve} - luka (ujemny stan)
 * zamknięta. To zmiana zachowania, nie refaktoryzacja: osobny commit i osobny test.
 */
class MarketplaceImport {
    private final Inventory inventory;
    private final WarehouseSelector selector;

    MarketplaceImport(Inventory inventory, WarehouseSelector selector) {
        this.inventory = inventory;
        this.selector = selector;
    }

    String importOrder(Order order) {
        String central = selector.central();
        inventory.warehouse(central).item(order.sku()).reserve(order.quantity());

        PriceQuote quote = PriceQuote.of(order.loyalCustomer(), order.quantity(), order.unitPrice());
        return order.id() + ": " + central + " " + order.quantity() + " x " + order.sku() + " = " + quote.total();
    }
}
