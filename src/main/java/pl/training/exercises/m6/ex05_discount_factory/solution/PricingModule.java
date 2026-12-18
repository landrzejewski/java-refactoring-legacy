package pl.training.exercises.m6.ex05_discount_factory.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex05_discount_factory.Customer;
import pl.training.exercises.m6.ex05_discount_factory.Pricing;

/** Punkt wejścia testów: składa koszyk i oferty. Nie zmieniaj sygnatury konstruktora. */
public class PricingModule implements Pricing {
    private final CartService cart = new CartService();
    private final OfferService offers = new OfferService();

    public PricingModule() {
    }

    @Override
    public BigDecimal cartTotal(Customer customer, BigDecimal amount, String coupon) {
        return cart.total(customer, amount, coupon);
    }

    @Override
    public String offerNote(Customer customer, BigDecimal amount) {
        return offers.note(customer, amount);
    }
}
