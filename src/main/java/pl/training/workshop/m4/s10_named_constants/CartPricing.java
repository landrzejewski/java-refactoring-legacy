package pl.training.workshop.m4.s10_named_constants;

import java.util.List;

/** Kontrakt sceny: wycena koszyka w danym statusie ({@code "NEW"}, {@code "PAID"}). Nie zmieniaj. */
public interface CartPricing {
    CartQuote quote(String status, List<CartItem> items);
}
