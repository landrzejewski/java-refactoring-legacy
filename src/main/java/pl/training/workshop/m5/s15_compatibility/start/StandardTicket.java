package pl.training.workshop.m5.s15_compatibility.start;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s15_compatibility.Column;

/**
 * Stan wyjściowy sceny s15: bilet normalny z własnym {@code price()} i adnotacją {@code @Column("cena")}.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Column("cena")
    public Money price() {
        return basePrice();
    }
}
