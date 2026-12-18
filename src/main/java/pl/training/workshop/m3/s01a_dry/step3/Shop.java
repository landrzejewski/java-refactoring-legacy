package pl.training.workshop.m3.s01a_dry.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01a_dry.CheckoutDocuments;

/** Punkt wejścia sceny: składa moduł zamówień i moduł faktur. */
public final class Shop implements CheckoutDocuments {
    private final LoyaltyDiscount loyalty = new LoyaltyDiscount();
    private final OrderConfirmation confirmation = new OrderConfirmation(loyalty);
    private final InvoiceIssuer invoices = new InvoiceIssuer(loyalty);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop() {
    }

    @Override
    public BigDecimal confirmationTotal(String customerName, int ordersCount, BigDecimal cartTotal) {
        return confirmation.total(new Customer(customerName, ordersCount), cartTotal);
    }

    @Override
    public String invoice(String customerName, int ordersCount, BigDecimal cartTotal) {
        return invoices.issue(new Customer(customerName, ordersCount), cartTotal);
    }
}
