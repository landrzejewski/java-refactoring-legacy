package pl.training.workshop.m6.s19_visitor.step3;

import pl.training.workshop.shared.Money;

/** Krok 3: bilet (VAT 8%) - czyste dane, bez {@code accept}; musi być wymieniony w {@code permits}. */
public record TicketItem(String title, String format, Money price) implements OrderItem {
}
