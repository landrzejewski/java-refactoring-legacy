package pl.training.workshop.m3.s03_cohesion_coupling.start;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/**
 * Import z marketplace: zawsze magazyn centralny i BEZ sprawdzenia stanu. Trzeci klient settera pominął
 * regułę - stan może zejść poniżej zera. Start utrwala tę lukę (test charakteryzujący), krok 1 ją zamyka.
 */
class MarketplaceImport {
    private final StockServiceDelegate stock;

    MarketplaceImport(StockServiceDelegate stock) {
        this.stock = stock;
    }

    String importOrder(Order order) {
        StockItem item = stock.getItem("CEN", order.sku());
        item.setAvailable(item.getAvailable() - order.quantity());

        QuoteBuilder quote = new QuoteBuilder();
        quote.setCustomer(order.loyalCustomer());
        quote.addLine(order.quantity(), order.unitPrice());
        quote.applyDiscount();
        return order.id() + ": CEN " + order.quantity() + " x " + order.sku() + " = " + quote.calculate();
    }
}
