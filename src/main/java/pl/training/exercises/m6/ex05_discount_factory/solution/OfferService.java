package pl.training.exercises.m6.ex05_discount_factory.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex05_discount_factory.Customer;
import pl.training.exercises.m6.ex05_discount_factory.solution.discount.CustomerDiscount;
import pl.training.exercises.m6.ex05_discount_factory.solution.discount.Discounts;

/** Oferty wysyłane klientom. Regułę wyboru rabatu zna fabryka, a nie oferta. */
public class OfferService {
    public String note(Customer customer, BigDecimal amount) {
        CustomerDiscount discount = Discounts.forCustomer(customer);
        String description = discount.describe();
        return "Cena: " + discount.applyTo(amount) + (description.isEmpty() ? "" : " (" + description + ")");
    }
}
