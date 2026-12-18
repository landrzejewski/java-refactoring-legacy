package pl.training.workshop.m6.s01_strategy.start;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Checkout;
import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Start: kasa sama wybiera algorytm kosztu dostawy łańcuchem warunków (slajd 6.1, Conditional Complexity).
 *
 * <p>Każda nowa metoda dostawy to edycja tej samej metody. Test paczkomatu przechodzi przez warunek kuriera,
 * a próg i opłata paczkomatu leżą w klasie obok stawki kuriera, choć żaden inny wariant ich nie używa.
 */
public class CheckoutService implements Checkout {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");
    private static final BigDecimal LOCKER_FEE = new BigDecimal("9.99");
    private static final BigDecimal FREE_LIMIT = new BigDecimal("200.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    @Override
    public BigDecimal shippingCost(Order order, String method) {
        if (method.equals("COURIER")) {
            return COURIER_FEE;
        } else if (method.equals("PARCEL_LOCKER")) {
            return order.total().compareTo(FREE_LIMIT) >= 0 ? BigDecimal.ZERO : LOCKER_FEE;
        } else if (method.equals("PICKUP")) {
            return BigDecimal.ZERO;
        }
        throw new IllegalArgumentException("unknown method: " + method);
    }

    @Override
    public BigDecimal total(Order order, String method) {
        return order.total().add(shippingCost(order, method));
    }
}
