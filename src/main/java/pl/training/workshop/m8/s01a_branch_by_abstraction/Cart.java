package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.util.List;

/** Koszyk w chwili wyceny. {@code express} oznacza dostawę ekspresową. */
public record Cart(List<CartLine> lines, boolean express) {
}
