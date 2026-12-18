package pl.training.workshop.m3.s03_cohesion_coupling.step1;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Sklep internetowy: stan pilnuje już {@link StockItem#reserve}; wybór magazynu i wycena jeszcze tutaj. */
class OnlineCheckout {
    private final StockServiceDelegate stock;

    OnlineCheckout(StockServiceDelegate stock) {
        this.stock = stock;
    }

    String place(Order order) {
        String chosen = "CEN";
        for (Warehouse warehouse : stock.getWarehouses()) {
            if (warehouse.getRegion().equals(order.region())
                    && stock.getItem(warehouse.getCode(), order.sku()).getAvailable() >= order.quantity()) {
                chosen = warehouse.getCode();
                break;
            }
        }
        stock.getItem(chosen, order.sku()).reserve(order.quantity());

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": " + chosen + " " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
