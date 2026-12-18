package pl.training.workshop.m6.s01_strategy.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Checkout;
import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Krok 1: metoda z warunkiem przeniesiona do klasy strategii (Move Method). Kasa tylko deleguje.
 *
 * <p>Dane trafiają do strategii jako parametry ({@code order}, {@code method}), a nie przez referencję
 * do kasy. Strategia nie zależy więc od interfejsu kontekstu (slajd „Dane strategii, moment wyboru…”).
 */
public class CheckoutService implements Checkout {
    // bez pól, więc jedna instancja może obsłużyć wszystkie wywołania
    private final ShippingCostCalculator calculator = new ShippingCostCalculator();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    @Override
    public BigDecimal shippingCost(Order order, String method) {
        return calculator.cost(order, method);
    }

    @Override
    public BigDecimal total(Order order, String method) {
        return order.total().add(shippingCost(order, method));
    }
}
