package pl.training.exercises.m6.ex05_discount_factory.solution.discount;

import pl.training.exercises.m6.ex05_discount_factory.Customer;

/**
 * Jedyny publiczny punkt tworzenia rabatów klienta (slajd 6.5, „Ukrycie klas za Fabryką”). Klienci znają tylko
 * {@link CustomerDiscount}, a klasy konkretne i reguła wyboru są w tym pakiecie.
 */
public final class Discounts {
    private static final int LOYALTY_THRESHOLD = 10;

    private Discounts() {
    }

    public static CustomerDiscount forCustomer(Customer customer) {
        return customer.completedOrders() >= LOYALTY_THRESHOLD
                ? LoyaltyDiscount.forOrders(customer.completedOrders())
                : new NoDiscount();
    }
}
