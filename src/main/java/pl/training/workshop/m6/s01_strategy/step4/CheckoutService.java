package pl.training.workshop.m6.s01_strategy.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Checkout;
import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Krok 4: kontekst Strategii. Warunek zniknął, a stary kalkulator został usunięty. Kasa prosi
 * {@link ShippingPolicies} o strategię dopiero przy liczeniu kosztu, więc nieznana metoda nadal
 * kończy się błędem w tym samym miejscu co w start, a jedna kasa obsługuje dowolne metody po kolei.
 */
public class CheckoutService implements Checkout {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    @Override
    public BigDecimal shippingCost(Order order, String method) {
        return ShippingPolicies.forMethod(method).cost(order);
    }

    @Override
    public BigDecimal total(Order order, String method) {
        return order.total().add(shippingCost(order, method));
    }
}
