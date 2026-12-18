package pl.training.workshop.m8.s03_preparatory;

import java.util.List;

/** Koszyk z opcjonalnym kuponem ({@code null}, gdy klient nie podał kuponu). */
public record Cart(List<CartLine> lines, String coupon) {
}
