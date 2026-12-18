package pl.training.workshop.m3.s03_cohesion_coupling.start;

import pl.training.workshop.m3.s03_cohesion_coupling.InsufficientStock;
import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Zamówienia telefoniczne: ta sama reguła wyboru magazynu i stanu, zapisana inaczej (strumień, odejmowanie). */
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
        StockItem item = stock.getItem(chosen, order.sku());
        int left = item.getAvailable() - order.quantity();
        if (left < 0) {
            throw new InsufficientStock(order.sku(), item.getAvailable(), order.quantity());
        }
        item.setAvailable(left);

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": " + chosen + " " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
