package pl.training.exercises.m3.ex01a_free_shipping.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m3.ex01a_free_shipping.CheckoutMessages;

/** Rozwiązanie: próg darmowej dostawy ma jednego właściciela, {@link FreeShippingRule}. */
public final class Checkout implements CheckoutMessages {
    private final FreeShippingRule rule = new FreeShippingRule();
    private final CartPage cart = new CartPage(rule);
    private final ConfirmationMail mail = new ConfirmationMail(rule);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Checkout() {
    }

    @Override
    public BigDecimal shippingCost(List<BigDecimal> linePrices) {
        return cart.shipping(linePrices);
    }

    @Override
    public String confirmationNote(List<BigDecimal> linePrices) {
        return mail.shippingNote(linePrices);
    }
}
