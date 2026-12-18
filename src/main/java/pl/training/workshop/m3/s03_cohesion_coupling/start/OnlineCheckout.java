package pl.training.workshop.m3.s03_cohesion_coupling.start;

import pl.training.workshop.m3.s03_cohesion_coupling.InsufficientStock;
import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Sklep internetowy: sam wybiera magazyn, sam pilnuje stanu i sam składa wycenę w odpowiedniej kolejności. */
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
        StockItem item = stock.getItem(chosen, order.sku());
        if (item.getAvailable() < order.quantity()) {
            throw new InsufficientStock(order.sku(), item.getAvailable(), order.quantity());
        }
        item.setAvailable(item.getAvailable() - order.quantity());

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": " + chosen + " " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
