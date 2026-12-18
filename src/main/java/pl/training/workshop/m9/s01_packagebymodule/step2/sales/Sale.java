package pl.training.workshop.m9.s01_packagebymodule.step2.sales;

import pl.training.workshop.shared.Money;

/** Krok 2: bez zmian. */
public record Sale(String screeningId, String email, int tickets, Money total) {
}
