package pl.training.exercises.m6.ex05_discount_factory.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex05_discount_factory.Customer;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.CustomerDiscount;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.LoyaltyDiscount;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.NoDiscount;

/** Oferty wysyłane klientom. Ta sama reguła wyboru rabatu co w koszyku, zapisana drugi raz. */
public class OfferService {
    public String note(Customer customer, BigDecimal amount) {
        CustomerDiscount discount = customer.completedOrders() >= 10
                ? new LoyaltyDiscount(customer.completedOrders())
                : new NoDiscount();
        String description = discount.describe();
        return "Cena: " + discount.applyTo(amount) + (description.isEmpty() ? "" : " (" + description + ")");
    }
}
