package pl.training.workshop.m9.s01_packagebymodule.step3.sales;

import pl.training.workshop.shared.Money;

/** Krok 3: wnętrze sprzedaży, widoczne tylko w pakiecie. */
record Sale(String screeningId, String email, int tickets, Money total) {
}
