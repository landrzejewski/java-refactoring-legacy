package pl.training.workshop.m9.s01_packagebymodule.step1.sales;

import pl.training.workshop.shared.Money;

/** Krok 1: przeniesione do modułu {@code sales}. Wcześniej leżało w {@code model} obok seansu. */
public record Sale(String screeningId, String email, int tickets, Money total) {
}
