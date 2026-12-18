package pl.training.exercises.m3.ex01a_free_shipping.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m3.ex01a_free_shipping.CheckoutMessages;

/** Start: próg darmowej dostawy zapisany dwa razy - raz pętlą, raz strumieniem. */
public final class Checkout implements CheckoutMessages {
    private final CartPage cart = new CartPage();
    private final ConfirmationMail mail = new ConfirmationMail();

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
