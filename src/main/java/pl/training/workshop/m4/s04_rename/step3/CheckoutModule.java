package pl.training.workshop.m4.s04_rename.step3;

import pl.training.workshop.m4.s04_rename.Checkout;
import pl.training.workshop.m4.s04_rename.Order;

/** Moduł zamówień: przełączony na nową nazwę {@code LoySrv.pointsFor} (krok 3). */
public class CheckoutModule implements Checkout {
    private final LoySrv loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutModule(LoySrv loyalty) {
        this.loyalty = loyalty;
    }

    @Override
    public String confirm(Order order) {
        loyalty.award(order);
        return "Zamówienie dla " + order.customerName() + ": +" + loyalty.pointsFor(order)
                + " pkt, saldo " + loyalty.balance(order.customerId());
    }
}
