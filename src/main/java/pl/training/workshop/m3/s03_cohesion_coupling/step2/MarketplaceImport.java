package pl.training.workshop.m3.s03_cohesion_coupling.step2;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/**
 * Import z marketplace: zawsze magazyn centralny. Od kroku 1 przez {@code reserve} - luka (ujemny stan)
 * zamknięta. To zmiana zachowania, nie refaktoryzacja: osobny commit i osobny test.
 */
class MarketplaceImport {
    private final StockServiceDelegate stock;

    MarketplaceImport(StockServiceDelegate stock) {
        this.stock = stock;
    }

    String importOrder(Order order) {
        stock.getItem("CEN", order.sku()).reserve(order.quantity());

        PriceQuote quote = PriceQuote.of(order.loyalCustomer(), order.quantity(), order.unitPrice());
        return order.id() + ": CEN " + order.quantity() + " x " + order.sku() + " = " + quote.total();
    }
}
