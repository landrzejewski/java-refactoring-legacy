package pl.training.workshop.m6.s01_strategy.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Checkout;
import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Kasa zna tylko interfejs {@link ShippingPolicy}. Strategię dobiera jedna metoda
 * {@link #policyFor(String)}, wywoływana przy liczeniu kosztu - tak jak dotąd warunek.
 *
 * <p>Wyboru nie przenosimy do konstruktora: metoda dostawy przychodzi z każdym zamówieniem, a wybór
 * w konstruktorze ustaliłby jeden wariant na całe życie kasy i przesunąłby moment błędu dla nieznanej
 * metody (slajd „Dane strategii, moment wyboru i koszty wzorca”).
 */
public class CheckoutService implements Checkout {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    @Override
    public BigDecimal shippingCost(Order order, String method) {
        return policyFor(method).cost(order);
    }

    @Override
    public BigDecimal total(Order order, String method) {
        return order.total().add(shippingCost(order, method));
    }

    private ShippingPolicy policyFor(String method) {
        return new ShippingCostCalculator(method);
    }
}
