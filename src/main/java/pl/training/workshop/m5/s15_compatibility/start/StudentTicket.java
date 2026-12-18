package pl.training.workshop.m5.s15_compatibility.start;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s15_compatibility.Column;

/**
 * Stan wyjściowy sceny s15: bilet studencki (25% zniżki) z własnym {@code price()} i {@code @Column("cena")}.
 *
 * Wtyczki partnerów skompilowane przeciw tej wersji mają w bajtkodzie wywołanie {@code StudentTicket.price()}.
 */
public final class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Column("cena")
    public Money price() {
        return basePrice().minus(basePrice().percent(25));
    }
}
