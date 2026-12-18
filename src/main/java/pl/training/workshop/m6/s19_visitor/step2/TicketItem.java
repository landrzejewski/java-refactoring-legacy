package pl.training.workshop.m6.s19_visitor.step2;

import pl.training.workshop.shared.Money;

/** Krok 2: bez zmian względem kroku 1 - bilet (VAT 8%) z {@code accept}. */
public record TicketItem(String title, String format, Money price) implements OrderItem {
    @Override
    public <R> R accept(OrderItemVisitor<R> visitor) {
        return visitor.visitTicket(this);
    }
}
