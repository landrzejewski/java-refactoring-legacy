package pl.training.workshop.m3.s03_cohesion_coupling.step1;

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

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": CEN " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
