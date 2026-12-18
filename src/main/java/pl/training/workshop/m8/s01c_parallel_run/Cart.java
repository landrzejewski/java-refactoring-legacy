package pl.training.workshop.m8.s01c_parallel_run;

import java.util.List;

/** Koszyk, dla którego klient prosi o ofertę. */
public record Cart(String cartId, String email, List<CartLine> lines) {
}
