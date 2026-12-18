package pl.training.workshop.m4.s04_rename.step1;

import pl.training.workshop.m4.s04_rename.Checkout;
import pl.training.workshop.m4.s04_rename.Order;

/** Moduł zamówień: klient publicznej metody {@code LoySrv.calc}, którego kod kontrolujemy. */
public class CheckoutModule implements Checkout {
    private final LoySrv loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutModule(LoySrv loyalty) {
        this.loyalty = loyalty;
    }

    @Override
    public String confirm(Order order) {
        loyalty.award(order);
        return "Zamówienie dla " + order.customerName() + ": +" + loyalty.calc(order)
                + " pkt, saldo " + loyalty.balance(order.customerId());
    }
}
