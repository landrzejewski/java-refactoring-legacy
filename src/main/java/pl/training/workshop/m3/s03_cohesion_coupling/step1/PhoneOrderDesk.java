package pl.training.workshop.m3.s03_cohesion_coupling.step1;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Zamówienia telefoniczne: stan pilnuje {@link StockItem#reserve}; wybór magazynu wciąż zapisany inaczej niż online. */
class PhoneOrderDesk {
    private final StockServiceDelegate stock;

    PhoneOrderDesk(StockServiceDelegate stock) {
        this.stock = stock;
    }

    String place(Order order) {
        String chosen = stock.getWarehouses().stream()
                .filter(w -> w.getRegion().equals(order.region()))
                .filter(w -> !(stock.getItem(w.getCode(), order.sku()).getAvailable() < order.quantity()))
                .map(Warehouse::getCode)
                .findFirst()
                .orElse("CEN");
        stock.getItem(chosen, order.sku()).reserve(order.quantity());

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": " + chosen + " " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
